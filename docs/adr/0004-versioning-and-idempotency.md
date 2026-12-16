# 4. URL versions with Sunset headers; required Idempotency-Key

Date: 2026-12-16 · Status: accepted

## Decision
- Major versions in the path (`/v1`, `/v2`). v1 keeps working with `Deprecation`, `Sunset: Thu, 01 Jul 2027` and a `Link` to the migration guide; v2 returns the new shape (weight object instead of grams, 6 statuses instead of 4).
- Every POST needs `Idempotency-Key`. The key, a SHA-256 of the body and the response are stored per account for 24 h: same key and body replays the stored response (200), same key with another body is 409.

## Options considered
- Header or media-type versions: harder to try in a browser, curl or logs.
- Optional idempotency keys: the retry that double-books a shipment is the one nobody thought to protect.

## Consequences
- Clients can retry any POST safely; the smoke test proves replay and conflict.
