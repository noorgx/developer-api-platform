# 1. Contract first: OpenAPI 3.1 is the source of truth

Date: 2026-12-16 · Status: accepted

## Context
Customers integrate through SDKs and docs. If code, docs and SDKs drift, integrations break in ways tests on our side do not see.

## Decision
- `contracts/openapi.yaml` is written first and owns every path, schema, header and error.
- SDKs (TypeScript, Python) are generated from it with OpenAPI Generator 7.17; CI regenerates and fails on any diff.
- The Redoc reference is built from it.
- Schemathesis fuzzes the running API against it (1,100+ generated requests per run); a response or status the contract does not list fails the build.

## Options considered
- Code first (springdoc annotations generate the spec): less typing, but the contract changes whenever someone renames a field, and reviewers review Java instead of the API.
- Hand-written SDKs: nicer ergonomics, but three copies of every change.

## Consequences
- Fuzzing found 15 issues before release (list in the README): 500s on NUL bytes, malformed query strings and multipart headers, HTML error pages, number-to-string coercion, unvalidated cursors. Each is fixed in the API or the contract.
- The generated TypeScript SDK has unused imports, so it is built as its own package instead of compiled with the console's strict settings.
