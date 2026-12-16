# 3. Webhooks: transactional outbox, signed, retried, SSRF-guarded

Date: 2026-12-16 · Status: accepted

## Context
A shipment change and its webhook must never disagree: no event for a change that rolled back, no lost event for one that committed. Receivers are slow or down, and their URLs are customer input.

## Decision
- The change and its `events` + `webhook_deliveries` rows are written in one transaction (outbox).
- The dispatcher claims due rows with `FOR UPDATE SKIP LOCKED`, leases them for 60 s, and sends in parallel on virtual threads with a 5 s timeout, outside the transaction.
- Signature: `t=<unix>,v1=HMAC-SHA256(secret, "t.body")`; receivers reject timestamps older than 5 minutes.
- Retries: 10 s doubling to 1 h, 8 attempts, then `failed`; customers redeliver through the API.
- URLs: production allows https only, to hosts that resolve to public addresses, checked at creation and before every send. Local runs allow only the test receiver.

## Options considered
- SQS + Lambda sender: managed retries, but a second system to keep in step with Postgres and no single view of delivery state per event.
- Send inside the request: simplest, but a slow receiver slows the customer's API call.

## Consequences
- Found in testing: 10,644 deliveries to fuzzed URLs blocked real ones when sends ran one by one inside the claiming transaction. Parallel sends with a lease fixed it; the allowlist stops test traffic leaving the machine.
- At-least-once: receivers dedupe on `Lanefield-Event-Id`.
