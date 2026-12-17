# Developer API platform: versioned REST API with keys, OAuth2, plan limits, signed webhooks and SDKs

Showcase project. Lanefield is a fictional freight company; all data is generated. Contract-first shipping API: one OpenAPI file drives the SDKs, the reference docs and a fuzzer that tests the running API on every build.

- **Spring Boot 4.2 (Java 21):** API keys and OAuth2 client credentials (Spring Authorization Server, JWT), plan rate limits in Redis, idempotent POSTs, RFC 9457 errors.
- **Kong 3.9** at the edge (DB-less): routing, size cap, Request-Id, CORS, metrics.
- **Webhooks:** transactional outbox, HMAC signatures, retries 10 s to 1 h, SSRF guard.
- **v1 and v2** side by side, v1 with `Deprecation` and `Sunset` headers.
- **SDKs** for TypeScript and Python, generated with OpenAPI Generator 7.17.
- **Developer console** (React, shadcn/ui) built on the TypeScript SDK; Redoc reference.
- **AWS Terraform:** WAF, ALB, Fargate (Kong + API), RDS, ElastiCache, CloudFront.

![Developer console: shipments moved to delivered by the carrier simulator](docs/screenshots/01-console-shipments.png)

## Results

Local, docker compose on one laptop. `bash scripts/verify.sh` reruns all of it from a fresh stack.

| What | Result |
|---|---|
| Load (k6 through Kong, 70% reads, 30% creates, 50 accounts) | **500 req/s** for 60 s, 30,001 requests, **0 failed** |
| Latency | reads p95 **2.2 ms**, creates p95 **6.6 ms** (max 4.0 s: JVM warm-up in the first seconds) |
| Contract fuzzing (Schemathesis 4.36, all checks) | **1,254 of 1,254** generated requests pass |
| End-to-end smoke (generated Python SDK) | **13 of 13**: idempotent replay 200, conflict 409, 422 field errors, OAuth2 token, 401, v1 sunset headers, 429 with Retry-After, shipment to delivered, every webhook signed, refused deliveries retried |
| Rate limit, free plan (burst 20, 10/s) | 40 parallel requests: **8 refused** with `Retry-After: 1` |
| Unit tests | **5** (signature and replay window, v1/v2 shapes, backoff, URL policy) |
| Terraform | `validate` passes |

## What testing found

The contract fuzzer found 15 issues before any customer would have. Each is fixed in the API or the contract:

1. NUL byte in a text field: Postgres error, 500
2. NUL byte in the list cursor: 500
3. Query string with a value and no name (`?=false`): 500
4. `multipart/form-data` without a boundary: 500
5. Header Tomcat rejects before Spring: HTML error page
6. Malformed URL rejected by the security firewall: Spring Boot's JSON, not problem+json
7. Out-of-range query parameter: 500 instead of 422
8. Weight under one gram: rounded to 0, check constraint, 500
9. Missing webhook `url`: 500
10. Unknown JSON fields accepted although the contract forbids them
11. Number sent for a string field silently converted (`123` to `"123"`)
12. Spaces-only text accepted by the contract, refused by the API
13. Emoji counted as 2 characters by Java, 1 by JSON Schema
14. Unknown `status` filter returned 200 with an empty list
15. 422 and 409 responses missing from the contract

Testing also found two design bugs, now fixed: each instance signed tokens with its own generated key (tokens failed on other instances), and slow webhook receivers blocked all deliveries because sends ran one at a time inside the claiming transaction.

## How it works

- **Auth:** `X-API-Key` (16-character prefix lookup, SHA-256 compared in constant time) or a bearer token from `POST /oauth2/token` (client credentials). Both resolve to the same account and plan.
- **Limits:** one Redis Lua token bucket per account (free 10/s burst 20, pro 100/s burst 200). `RateLimit-*` headers on every response; 429 with `Retry-After`. Redis down: requests pass and the error is counted.
- **Idempotency:** every POST needs `Idempotency-Key`. Same key and body: the stored response again (200). Same key, other body: 409.
- **Webhooks:** the shipment change, its event and its delivery rows commit together. The dispatcher claims due rows with `SKIP LOCKED`, leases them for 60 s and sends in parallel (virtual threads, 5 s timeout). `Lanefield-Signature: t=<unix>,v1=HMAC-SHA256(secret, "t.body")`. 8 attempts, then `failed`; customers redeliver with `POST /v2/events/{id}/redeliver`.
- **SSRF guard:** production allows only https URLs that resolve to public addresses, checked at creation and before every send. Local runs allow only the test receiver.
- **Versions:** `/v1/shipments/{id}` keeps the old shape (grams, 4 statuses) with `Sunset: Thu, 01 Jul 2027`.

Layout:

```
contracts/openapi.yaml    source of truth
api/                      Spring Boot service (auth, shipments, webhooks, support)
sdks/                     generated TypeScript and Python clients
web/                      developer console (React, shadcn/ui, TypeScript SDK)
ops/                      Kong config and production image
loadtest/                 k6 script
scripts/                  smoke test, verify, webhook receiver, diagram generator
deploy/terraform/         AWS
docs/                     ADRs, diagrams, screenshots
```

## Screenshots

<!-- gallery:screenshots:start -->
4 screenshots from local runs (showcase, not client data).

<table>
<tr><td width="50%" valign="top"><a href="docs/screenshots/01-console-shipments.png"><img src="docs/screenshots/01-console-shipments.png" alt="Shipments moved to delivered by the carrier simulator"></a><br><sub>Shipments moved to delivered by the carrier simulator</sub></td><td width="50%" valign="top"><a href="docs/screenshots/02-console-events.png"><img src="docs/screenshots/02-console-events.png" alt="Events with delivery counts and redeliver"></a><br><sub>Events with delivery counts and redeliver</sub></td></tr>
<tr><td width="50%" valign="top"><a href="docs/screenshots/03-console-webhooks.png"><img src="docs/screenshots/03-console-webhooks.png" alt="Webhook endpoints and the signature format"></a><br><sub>Webhook endpoints and the signature format</sub></td><td width="50%" valign="top"><a href="docs/screenshots/04-api-reference.png"><img src="docs/screenshots/04-api-reference.png" alt="Redoc reference built from the contract"></a><br><sub>Redoc reference built from the contract</sub></td></tr>
</table>
<!-- gallery:screenshots:end -->

## Architecture

Generated by `scripts/generate_diagrams.py`.

<!-- gallery:architecture:start -->
Nine draw.io diagrams; source in `docs/diagrams/architecture.drawio`. Click for full size.

<table>
<tr><td width="33%" valign="top"><a href="docs/diagrams/1-context.png"><img src="docs/diagrams/1-context.png" alt="1. System context"></a><br><sub>1. System context</sub></td><td width="33%" valign="top"><a href="docs/diagrams/2-containers.png"><img src="docs/diagrams/2-containers.png" alt="2. Containers"></a><br><sub>2. Containers</sub></td><td width="33%" valign="top"><a href="docs/diagrams/3-deployment.png"><img src="docs/diagrams/3-deployment.png" alt="3. Deployment (AWS)"></a><br><sub>3. Deployment (AWS)</sub></td></tr>
<tr><td width="33%" valign="top"><a href="docs/diagrams/4-data-flow.png"><img src="docs/diagrams/4-data-flow.png" alt="4. Data flow"></a><br><sub>4. Data flow</sub></td><td width="33%" valign="top"><a href="docs/diagrams/5-sequence.png"><img src="docs/diagrams/5-sequence.png" alt="5. Sequence: create a shipment"></a><br><sub>5. Sequence: create a shipment</sub></td><td width="33%" valign="top"><a href="docs/diagrams/6-use-cases.png"><img src="docs/diagrams/6-use-cases.png" alt="6. Use cases"></a><br><sub>6. Use cases</sub></td></tr>
<tr><td width="33%" valign="top"><a href="docs/diagrams/7-modules.png"><img src="docs/diagrams/7-modules.png" alt="7. Modules"></a><br><sub>7. Modules</sub></td><td width="33%" valign="top"><a href="docs/diagrams/8-data-model.png"><img src="docs/diagrams/8-data-model.png" alt="8. ERD"></a><br><sub>8. ERD</sub></td><td width="33%" valign="top"><a href="docs/diagrams/9-state-machines.png"><img src="docs/diagrams/9-state-machines.png" alt="9. State machines"></a><br><sub>9. State machines</sub></td></tr>
</table>
<!-- gallery:architecture:end -->

## Run it

Needs Docker and uv.

```bash
docker compose up -d --build --wait        # Postgres, Redis, API, Kong :8000, webhook receiver
bash scripts/verify.sh                     # smoke + fuzzing + load, from a fresh stack
cd web && npm ci && npx vite               # console on :5196, reference at /docs/index.html
```

Local test values (admin token, database password) are in `.env.example`. An account: `POST :8080/admin/accounts` with `X-Admin-Token`.

## Cloud version

AWS Terraform in `deploy/terraform` (`validate` passes): WAF, ALB, Fargate (Kong + API), RDS, ElastiCache, CloudFront.

Cost, AWS eu-west-1, as sized in Terraform, list prices, before traffic:

| Item | Per month |
|---|---|
| RDS PostgreSQL db.r7g.large Multi-AZ | about $350 |
| NAT gateways, one per AZ (x3) | about $105 |
| Fargate ARM: API 3 x 1 vCPU / 2 GB, Kong 2 x 0.5 vCPU / 1 GB | about $115 |
| ElastiCache Valkey t4g.small x2 | about $50 |
| ALB, WAF (2 rules), CloudFront, Secrets Manager, CloudWatch | about $60 |
| **Total** | **about $680** |

A staging copy with single-AZ RDS (db.t4g.medium) and one NAT is about $200.

## Decisions

<!-- gallery:decisions:start -->
- [1. Contract first: OpenAPI 3.1 is the source of truth](docs/adr/0001-contract-first-openapi.md)
- [2. Kong at the edge, plan limits inside the API](docs/adr/0002-kong-edge-limits-in-api.md)
- [3. Webhooks: transactional outbox, signed, retried, SSRF-guarded](docs/adr/0003-webhooks-outbox.md)
- [4. URL versions with Sunset headers; required Idempotency-Key](docs/adr/0004-versioning-and-idempotency.md)
<!-- gallery:decisions:end -->

## Limits

- Not deployed: Terraform validates, `apply` needs an AWS account and certificates.
- CI workflow is committed but has not run (GitHub Actions billing).
- Load numbers are from one laptop; production capacity needs a run on Fargate.
- The carrier is a simulator; account onboarding is an admin endpoint, not a sign-up flow.
