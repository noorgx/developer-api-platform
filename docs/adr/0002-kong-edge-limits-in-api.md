# 2. Kong at the edge, plan limits inside the API

Date: 2026-12-16 · Status: accepted

## Context
Limits must follow the customer's plan (free 10 req/s, burst 20; pro 100 req/s, burst 200) and apply to both API keys and OAuth2 tokens. Kong's rate-limiting plugin keys on consumer or IP and needs Kong to know every account.

## Decision
- Kong 3.9 DB-less: routing, request size cap, Request-Id, CORS, Prometheus, and a coarse per-IP ceiling.
- The API authenticates (API key or JWT), resolves the account and plan, then runs a Redis token bucket in one Lua script. It returns IETF RateLimit headers and 429 with Retry-After.
- Redis down: fail open, logged and counted. A limiter outage must not become an API outage.

## Options considered
- Kong consumers per account with the rate-limiting-advanced plugin: needs Kong Enterprise or a sync job keeping consumers in step with accounts.
- AWS API Gateway usage plans: per API key only, not per OAuth2 client; 10,000 req/s account limit shared by all.

## Consequences
- One place knows accounts and plans. Kong stays stateless and replaceable.
- Every request makes one Redis call; the load test at 500 req/s kept p95 under 12 ms including it.
