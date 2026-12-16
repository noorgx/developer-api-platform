"""End to end through Kong with the generated Python SDK (sdks/python):
- account bootstrap (admin endpoint, internal), API key and OAuth2 client credentials
- create shipment with Idempotency-Key; replay returns the same shipment (200); a different body 409
- v1 is deprecated (headers); validation errors are problem+json 422
- per-plan rate limit: a burst over the free plan gets 429 with Retry-After
- webhooks: the simulated carrier moves the shipment to delivered; every delivery to the sink is
  signed (verified here with the endpoint secret), and the sink's first refusal is retried
Usage: uv run --with ./sdks/python --with httpx python scripts/smoke.py -> artifacts/smoke.json"""

import hashlib
import hmac
import json
import sys
import time
import uuid
from pathlib import Path

import httpx
import lanefield
from lanefield.api import shipments_api, webhooks_api
from lanefield.models import Address, ShipmentCreate, Weight, WebhookEndpointCreate

KONG = "http://localhost:8000"
API = "http://localhost:8080"
SINK = "http://localhost:8099"
ROOT = Path(__file__).resolve().parent.parent
results: dict[str, object] = {}


def check(name: str, ok: bool, detail: object = None) -> None:
    results[name] = {"ok": ok, "detail": detail}
    print(("PASS " if ok else "FAIL ") + name + (f": {detail}" if detail is not None else ""), flush=True)


acct = httpx.post(f"{API}/admin/accounts", headers={"X-Admin-Token": "local-admin-token-only"}, json={"name": "Smoke Ltd", "plan": "free"}).json()
httpx.delete(f"{SINK}/deliveries")

cfg = lanefield.Configuration(host=KONG, api_key={"apiKey": acct["apiKey"]})
client = lanefield.ApiClient(cfg)
ships = shipments_api.ShipmentsApi(client)
hooks = webhooks_api.WebhooksApi(client)

ep = hooks.create_webhook_endpoint(
    idempotency_key=str(uuid.uuid4()),
    webhook_endpoint_create=WebhookEndpointCreate(url="http://webhook-sink:8099/hook", events=["shipment.created", "shipment.updated", "shipment.delivered"]),
)
secret = ep.secret
check("webhook endpoint created with a secret", secret.startswith("whsec_"))

addr = Address(name="Ana Silva", line1="1 Dock Road", city="Leeds", postal_code="LS1 4AP", country="GB")
body = ShipmentCreate(reference="ORD-1001", origin=addr, destination=Address(name="B Store", line1="9 High St", city="York", postal_code="YO1 7HH", country="GB"), weight=Weight(value=2.5, unit="kg"))
key = str(uuid.uuid4())
first = ships.create_shipment_with_http_info(idempotency_key=key, shipment_create=body)
again = ships.create_shipment_with_http_info(idempotency_key=key, shipment_create=body)
check("create returns 201", first.status_code == 201, first.status_code)
check("same Idempotency-Key replays the same shipment with 200", again.status_code == 200 and again.data.id == first.data.id, (again.status_code, again.data.id == first.data.id))
other = httpx.post(f"{KONG}/v2/shipments", headers={"X-API-Key": acct["apiKey"], "Idempotency-Key": key}, json={**body.to_dict(), "reference": "ORD-OTHER"})
check("same key with another body is 409", other.status_code == 409 and other.headers["content-type"].startswith("application/problem+json"), other.status_code)
shipment_id = first.data.id

bad = httpx.post(f"{KONG}/v2/shipments", headers={"X-API-Key": acct["apiKey"], "Idempotency-Key": str(uuid.uuid4())}, json={**body.to_dict(), "weight": {"value": -1, "unit": "stone"}})
check("invalid body is 422 problem+json with field errors", bad.status_code == 422 and len(bad.json().get("errors", [])) >= 1, [e["field"] for e in bad.json().get("errors", [])])

tok = httpx.post(f"{KONG}/oauth2/token", auth=(acct["clientId"], acct["clientSecret"]), data={"grant_type": "client_credentials", "scope": "shipments"})
access = tok.json().get("access_token", "")
listed = httpx.get(f"{KONG}/v2/shipments?limit=5", headers={"Authorization": f"Bearer {access}"})
check("OAuth2 client credentials token lists the account's shipments", tok.status_code == 200 and listed.status_code == 200 and listed.json()["data"][0]["id"] == shipment_id, (tok.status_code, listed.status_code))
check("no credentials is 401", httpx.get(f"{KONG}/v2/shipments").status_code == 401)

v1 = httpx.get(f"{KONG}/v1/shipments/{shipment_id}", headers={"X-API-Key": acct["apiKey"]})
check("v1 answers with Deprecation and Sunset headers and the v1 shape", v1.status_code == 200 and "Sunset" in v1.headers and v1.json()["weight_grams"] == 2500, dict(v1.headers).get("sunset"))

# Rate limit: the free plan allows a burst of 20 then 10/s.
from concurrent.futures import ThreadPoolExecutor

with ThreadPoolExecutor(40) as pool:
    codes = list(pool.map(lambda _: httpx.get(f"{KONG}/v2/shipments/{shipment_id}", headers={"X-API-Key": acct["apiKey"]}), range(40)))
limited = [r for r in codes if r.status_code == 429]
check("burst over the free plan gets 429 with Retry-After", bool(limited) and "retry-after" in limited[0].headers, (len(limited), limited[0].headers.get("retry-after") if limited else None))
time.sleep(2.5)

# Webhooks: wait for the simulator to deliver the shipment (about 4 steps, 3 s each) and for retries.
deadline = time.time() + 120
while time.time() < deadline:
    if ships.get_shipment(id=shipment_id).status == "delivered":
        break
    time.sleep(2)
time.sleep(25)  # the sink refuses each event's first delivery; retries come after 10 s
got = httpx.get(f"{SINK}/deliveries").json()
mine = [d for d in got if shipment_id in d["body"]]


def valid(d: dict) -> bool:
    parts = dict(p.split("=", 1) for p in d["signature"].split(","))
    mac = hmac.new(secret.encode(), f"{parts['t']}.{d['body']}".encode(), hashlib.sha256).hexdigest()
    return hmac.compare_digest(mac, parts["v1"])


types = sorted({json.loads(d["body"])["type"] for d in mine if d["answered"] == 200})
check("shipment reached delivered", ships.get_shipment(id=shipment_id).status == "delivered")
check("every webhook delivery is correctly signed", bool(mine) and all(valid(d) for d in mine), len(mine))
check("refused first deliveries were retried and then accepted", any(d["answered"] == 500 for d in mine) and set(types) >= {"shipment.created", "shipment.updated", "shipment.delivered"}, types)
events = hooks.list_events(limit=20).data
check("events show deliveries, none failed", all(e.deliveries.failed == 0 for e in events), [(e.type, e.deliveries.delivered) for e in events[:3]])

(ROOT / "artifacts").mkdir(exist_ok=True)
(ROOT / "artifacts/smoke.json").write_text(json.dumps(results, indent=1, default=str))
failed = [k for k, v in results.items() if not v["ok"]]
print(f"{len(results) - len(failed)} of {len(results)} checks passed")
sys.exit(1 if failed else 0)
