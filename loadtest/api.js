// k6 through Kong: 70% reads, 30% creates with Idempotency-Key, spread over 50 pro accounts so the
// per-account limits do not cap the run (a separate scenario checks the limit itself).
// Run: docker run --rm --network developer-api-platform_default -v $PWD/loadtest:/s grafana/k6 run /s/api.js
import http from "k6/http";
import { check } from "k6";
import { SharedArray } from "k6/data";

const keys = new SharedArray("keys", () => JSON.parse(open("/s/keys.json")));
const BASE = __ENV.BASE || "http://kong:8000";

export const options = {
  scenarios: {
    traffic: { executor: "constant-arrival-rate", rate: 500, timeUnit: "1s", duration: "60s", preAllocatedVUs: 100, maxVUs: 400 },
  },
  thresholds: { http_req_failed: ["rate<0.01"], "http_req_duration{kind:read}": ["p(95)<100"], "http_req_duration{kind:create}": ["p(95)<200"] },
};

const body = JSON.stringify({
  reference: "LOAD",
  origin: { name: "A", line1: "1 Dock Rd", city: "Leeds", postal_code: "LS1 4AP", country: "GB" },
  destination: { name: "B", line1: "9 High St", city: "York", postal_code: "YO1 7HH", country: "GB" },
  weight: { value: 1.2, unit: "kg" },
});

export default function () {
  const key = keys[Math.floor(Math.random() * keys.length)];
  const h = { "X-API-Key": key, "Content-Type": "application/json" };
  if (Math.random() < 0.3) {
    const r = http.post(`${BASE}/v2/shipments`, body, { headers: { ...h, "Idempotency-Key": `${__VU}-${__ITER}-${Date.now()}` }, tags: { kind: "create" } });
    check(r, { "201": (x) => x.status === 201 });
  } else {
    const r = http.get(`${BASE}/v2/shipments?limit=20`, { headers: h, tags: { kind: "read" } });
    check(r, { "200": (x) => x.status === 200 });
  }
}
