"""Local webhook receiver: keeps every delivery (raw body and headers) so tests can verify the
Lanefield-Signature with the endpoint's secret. FAIL_FIRST=1 answers 500 to the first delivery of
each event, to exercise retries. GET /deliveries lists them; DELETE /deliveries clears."""

import json
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

FAIL_FIRST = os.environ.get("FAIL_FIRST") == "1"
deliveries: list[dict] = []
seen: set[str] = set()


class H(BaseHTTPRequestHandler):
    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("content-length", 0))).decode()
        event = self.headers.get("Lanefield-Event-Id", "")
        first = event not in seen
        seen.add(event)
        status = 500 if (FAIL_FIRST and first) else 200
        deliveries.append({"event_id": event, "signature": self.headers.get("Lanefield-Signature", ""), "body": body, "answered": status})
        self.send_response(status)
        self.end_headers()

    def do_GET(self):
        data = json.dumps(deliveries).encode()
        self.send_response(200)
        self.send_header("content-type", "application/json")
        self.end_headers()
        self.wfile.write(data)

    def do_DELETE(self):
        deliveries.clear()
        seen.clear()
        self.send_response(204)
        self.end_headers()

    def log_message(self, *a):
        pass


ThreadingHTTPServer(("0.0.0.0", 8099), H).serve_forever()
