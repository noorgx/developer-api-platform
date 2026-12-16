#!/usr/bin/env bash
# Full local check: fresh stack, smoke through Kong with the Python SDK, contract fuzzing, k6 load.
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose down -v --remove-orphans >/dev/null 2>&1 || true
docker compose up -d --build --wait >/dev/null
uv run --no-project --with ./sdks/python --with httpx python scripts/smoke.py
uv run --no-project --with httpx python - <<'PY'
import json, httpx
keys = [httpx.post("http://localhost:8080/admin/accounts", headers={"X-Admin-Token": "local-admin-token-only"}, json={"name": f"load-{i}", "plan": "pro"}).json()["apiKey"] for i in range(51)]
json.dump(keys, open("loadtest/keys.json", "w"))
PY
SCHEMATHESIS_API_KEY=$(python -c "import json; print(json.load(open('loadtest/keys.json'))[50])") PYTHONUTF8=1 \
  uvx schemathesis==4.36.2 run contracts/openapi.yaml --checks all --exclude-checks unsupported_method,positive_data_acceptance --max-examples 100 --no-color \
  --report junit --report-dir artifacts/schemathesis | sed -n '/SUMMARY/,$p'
MSYS_NO_PATHCONV=1 docker run --rm --network developer-api-platform_default -v "$PWD/loadtest:/s" grafana/k6:1.4.0 run --quiet --summary-export /s/summary.json /s/api.js
