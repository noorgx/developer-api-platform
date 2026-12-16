"""Writes docs/diagrams/architecture.drawio (9 pages). Run: python scripts/generate_diagrams.py
Export: draw.io -x -f png -p <page, from 1> -o docs/diagrams/<n>.png docs/diagrams/architecture.drawio
"""

import pathlib
from xml.sax.saxutils import escape

OUT = pathlib.Path(__file__).resolve().parent.parent / "docs" / "diagrams" / "architecture.drawio"

# One color meaning on every page
OURS = "#1971C2"  # built in this repo
EXT = "#E8590C"  # outside systems and people's tools
DATA = "#2B8A3E"  # data stores, queues, caches
INFRA = "#495057"  # hosting, CI, network
RED = "#C92A2A"  # failure path
GREY = "#868E96"
FILL = {OURS: "#E7F5FF", EXT: "#FFF4E6", DATA: "#EBFBEE", INFRA: "#F1F3F5", RED: "#FFF5F5"}

# AWS architecture icon colors (official categories)
AWS_COMPUTE = "#ED7100"
AWS_DB = "#C925D1"
AWS_STORAGE = "#7AA116"
AWS_NET = "#8C4FFF"
AWS_SEC = "#DD344C"
AWS_MGMT = "#E7157B"
AWS_APP = "#E7157B"


class Page:
    def __init__(self, key, name, w=1500, h=900):
        self.key, self.name, self.w, self.h = key, name, w, h
        self.cells, self.n = [], 1

    def id(self):
        self.n += 1
        return f"{self.key}{self.n}"

    def add(self, style, value="", x=0, y=0, w=120, h=60, parent="1", edge=False, src=None, tgt=None, points=None):
        cid = self.id()
        a = f'id="{cid}" value="{escape(value, {chr(34): "&quot;"})}" style="{style}" parent="{parent}"'
        if edge:
            a += ' edge="1"' + (f' source="{src}"' if src else "") + (f' target="{tgt}"' if tgt else "")
            pts = ""
            if points:
                pts = '<Array as="points">' + "".join(f'<mxPoint x="{px}" y="{py}"/>' for px, py in points) + "</Array>"
            geo = f'<mxGeometry relative="1" as="geometry">{pts}</mxGeometry>'
        else:
            a += ' vertex="1"'
            geo = f'<mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry"/>'
        self.cells.append(f"<mxCell {a}>{geo}</mxCell>")
        return cid

    def title(self, text, sub=""):
        self.add("text;html=1;fontSize=20;fontStyle=1;align=left;verticalAlign=middle;", text, 40, 16, 1000, 32)
        if sub:
            self.add(
                "text;html=1;fontSize=12;fontColor=#495057;align=left;verticalAlign=middle;", sub, 40, 46, 1300, 22
            )

    def box(self, label, x, y, w, h, color, bold=False, size=12):
        return self.add(
            f"rounded=1;arcSize=8;html=1;whiteSpace=wrap;fillColor={FILL.get(color, '#FFFFFF')};strokeColor={color};"
            f"strokeWidth=1.5;fontSize={size};{'fontStyle=1;' if bold else ''}",
            label,
            x,
            y,
            w,
            h,
        )

    def db(self, label, x, y, w=120, h=74, color=DATA):
        return self.add(
            f"shape=cylinder3;boundedLbl=1;backgroundOutline=1;size=10;html=1;whiteSpace=wrap;fillColor={FILL[color]};"
            f"strokeColor={color};strokeWidth=1.5;fontSize=11;",
            label,
            x,
            y,
            w,
            h,
        )

    def queue(self, label, x, y, w=150, h=48):
        return self.add(
            f"shape=mxgraph.basic.layered_rect;dx=8;html=1;whiteSpace=wrap;fillColor={FILL[DATA]};strokeColor={DATA};"
            "strokeWidth=1.5;fontSize=11;",
            label,
            x,
            y,
            w,
            h,
        )

    def redis(self, label, x, y, size=54):
        # Official Redis logo shape from the draw.io "mscae" / "cisco" set is not stable; use the AWS ElastiCache icon.
        return self.aws("elasticache_for_redis", label, x, y, AWS_DB, size)

    def group(self, label, x, y, w, h, color, dashed=True):
        return self.add(
            f"rounded=1;arcSize=3;html=1;fillColor=none;{'dashed=1;' if dashed else ''}strokeColor={color};strokeWidth=2;"
            f"verticalAlign=top;align=left;spacingLeft=10;spacingTop=4;fontStyle=1;fontColor={color};fontSize=12;",
            label,
            x,
            y,
            w,
            h,
        )

    def aws_group(self, kind, label, x, y, w, h, stroke, dashed=False):
        icons = {
            "cloud": "group_aws_cloud_alt",
            "region": "group_region",
            "vpc": "group_vpc2",
            "public": "group_security_group",
            "private": "group_security_group",
            "az": None,
        }
        icon = icons.get(kind)
        style = (
            f"points=[];outlineConnect=0;html=1;whiteSpace=wrap;fontSize=12;fontStyle=1;container=1;collapsible=0;"
            f"recursiveResize=0;shape=mxgraph.aws4.group;grIcon=mxgraph.aws4.{icon};strokeColor={stroke};fillColor=none;"
            f"verticalAlign=top;align=left;spacingLeft=30;fontColor={stroke};{'dashed=1;' if dashed else 'dashed=0;'}"
            if icon
            else f"rounded=0;html=1;fillColor=none;dashed=1;strokeColor={stroke};verticalAlign=top;align=center;fontColor={stroke};fontSize=12;fontStyle=1;"
        )
        return self.add(style, label, x, y, w, h)

    def aws(self, res, label, x, y, color, size=54):
        return self.add(
            f"sketch=0;outlineConnect=0;fontColor=#232F3E;gradientColor=none;fillColor={color};strokeColor=#ffffff;dashed=0;"
            f"verticalLabelPosition=bottom;verticalAlign=top;align=center;html=1;fontSize=11;fontStyle=0;aspect=fixed;"
            f"shape=mxgraph.aws4.resourceIcon;resIcon=mxgraph.aws4.{res};labelBackgroundColor=#FFFFFF;",
            label,
            x,
            y,
            size,
            size,
        )

    def person(self, label, x, y):
        return self.add(
            "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;fontSize=12;"
            "strokeColor=#343A40;fillColor=#FFFFFF;",
            label,
            x,
            y,
            30,
            56,
        )

    def arrow(self, s, t, label="", color=GREY, dashed=False, points=None, both=False):
        return self.add(
            f"edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;endArrow=block;endFill=1;strokeColor={color};strokeWidth=1.5;"
            f"fontSize=10;labelBackgroundColor=#FFFFFF;{'dashed=1;' if dashed else ''}{'startArrow=block;startFill=1;' if both else ''}",
            label,
            edge=True,
            src=s,
            tgt=t,
            points=points,
        )

    def line(self, s, t, label=""):
        return self.add(
            f"endArrow=none;html=1;strokeColor={GREY};fontSize=10;labelBackgroundColor=#FFFFFF;",
            label,
            edge=True,
            src=s,
            tgt=t,
        )

    def text(self, label, x, y, w=300, h=24, size=11, bold=False, color="#212529", align="left"):
        return self.add(
            f"text;html=1;whiteSpace=wrap;align={align};verticalAlign=middle;fontSize={size};fontColor={color};"
            f"{'fontStyle=1;' if bold else ''}",
            label,
            x,
            y,
            w,
            h,
        )

    def legend(self, x, y):
        self.text("Legend", x, y, 120, 20, 12, True)
        for i, (c, t) in enumerate(
            [
                (OURS, "Built in this repo"),
                (EXT, "Outside system / user tool"),
                (DATA, "Data store / queue / cache"),
                (INFRA, "Hosting / CI / network"),
                (RED, "Failure path"),
            ]
        ):
            self.add(
                f"rounded=1;html=1;fillColor={FILL[c]};strokeColor={c};strokeWidth=1.5;", "", x, y + 26 + i * 22, 16, 14
            )
            self.text(t, x + 24, y + 21 + i * 22, 190, 22, 11)

    def table(self, title, fields, x, y, color=DATA, w=240):
        h = 26 + 16 * len(fields)
        cid = self.add(
            f"swimlane;fontStyle=1;startSize=26;fillColor={FILL.get(color, '#fff')};strokeColor={color};html=1;fontSize=12;",
            title,
            x,
            y,
            w,
            h,
        )
        self.add(
            "text;html=1;align=left;verticalAlign=top;spacingLeft=6;fontSize=10;whiteSpace=wrap;",
            "<br>".join(fields),
            0,
            26,
            w,
            h - 26,
            parent=cid,
        )
        return cid

    def az(self, path, label, x, y, size=50):
        return self.add(
            f"image;aspect=fixed;html=1;points=[];align=center;fontSize=11;image=img/lib/azure2/{path}.svg;"
            "verticalLabelPosition=bottom;verticalAlign=top;labelBackgroundColor=#FFFFFF;",
            label,
            x,
            y,
            size,
            size,
        )

    def phone(self, label, x, y, color=OURS):
        return self.add(
            f"shape=mxgraph.android.phone2;strokeWidth=2;html=1;fillColor={FILL[color]};strokeColor={color};"
            "verticalLabelPosition=bottom;verticalAlign=top;fontSize=11;whiteSpace=wrap;",
            label,
            x,
            y,
            50,
            90,
        )

    def state(self, label, x, y, color=OURS, w=150, h=50):
        return self.add(
            f"rounded=1;arcSize=30;html=1;whiteSpace=wrap;fillColor={FILL[color]};strokeColor={color};fontSize=11;",
            label,
            x,
            y,
            w,
            h,
        )

    def dot(self, x, y):
        return self.add("ellipse;html=1;fillColor=#212529;strokeColor=none;", "", x, y, 20, 20)

    def xml(self):
        edges = [c for c in self.cells if 'edge="1"' in c]
        others = [c for c in self.cells if 'edge="1"' not in c]
        body = '<mxCell id="0"/><mxCell id="1" parent="0"/>' + "".join(edges + others)
        return (
            f'<diagram id="{self.key}" name="{escape(self.name)}"><mxGraphModel dx="{self.w}" dy="{self.h}" grid="1" gridSize="10" '
            f'guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="{self.w}" '
            f'pageHeight="{self.h}" math="0" shadow="0"><root>{body}</root></mxGraphModel></diagram>'
        )


pages = []


def msg(p, xs, a, b, label, y, color="#212529"):
    p.add(
        f"endArrow=block;endFill=1;html=1;strokeColor={color};fontSize=10;labelBackgroundColor=#FFFFFF;verticalAlign=bottom;fontColor={color};",
        label,
        edge=True,
    )
    p.cells[-1] = p.cells[-1].replace(
        '<mxGeometry relative="1" as="geometry"></mxGeometry>',
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="{xs[a]}" y="{y}" as="sourcePoint"/><mxPoint x="{xs[b]}" y="{y}" as="targetPoint"/></mxGeometry>'
        if a != b
        # A call to itself: a short loop to the right of the lifeline.
        else f'<mxGeometry relative="1" as="geometry"><mxPoint x="{xs[a]}" y="{y - 8}" as="sourcePoint"/><mxPoint x="{xs[a]}" y="{y + 8}" as="targetPoint"/>'
        f'<Array as="points"><mxPoint x="{xs[a] + 40}" y="{y - 8}"/><mxPoint x="{xs[a] + 40}" y="{y + 8}"/></Array></mxGeometry>',
    )


def lifelines(p, cols, top=90, gap=270, x0=60, height=780):
    xs = []
    for i, (n, c) in enumerate(cols):
        x = x0 + i * gap
        xs.append(x + 90)
        p.box(f"<b>{n}</b>", x, top, 180, 40, c)
        p.add(
            f"line;strokeWidth=1;direction=south;html=1;dashed=1;strokeColor={GREY};", "", x + 89, top + 40, 2, height
        )
    return xs


# ---------- 1. Context ----------
p = Page("ctx", "1 System context", 1450, 700)
p.title("System context (C4 level 1)", "Shippers integrate with the Lanefield freight API (showcase, fictional company)")
dev = p.person("Customer developer", 60, 150)
sysu = p.person("Customer system<br>(server to server)", 60, 400)
app = p.box("<b>Lanefield developer platform</b><br>versioned REST API, API keys + OAuth2,<br>plan rate limits, signed webhooks,<br>SDKs, docs, console", 420, 260, 360, 130, OURS)
hook = p.box("<b>Customer webhook receiver</b><br>verifies signature, dedupes by event id", 900, 120, 300, 70, EXT)
car = p.box("<b>Carrier network</b><br>scan events (simulated here)", 900, 260, 300, 60, EXT)
ops = p.box("<b>Lanefield operations</b><br>onboarding, alarms, dashboards", 900, 400, 300, 60, INFRA)
p.arrow(dev, app, "docs, console, SDKs")
p.arrow(sysu, app, "HTTPS + key or token")
p.arrow(app, hook, "shipment.* events (HMAC)")
p.arrow(car, app, "status updates")
p.arrow(app, ops, "")
p.legend(1230, 520)
pages.append(p)

# ---------- 2. Containers ----------
p = Page("cnt", "2 Containers", 1500, 860)
p.title("Containers (C4 level 2)", "Kong at the edge; the Spring Boot API owns auth, plans, limits and webhooks")
cli = p.box("<b>Client</b><br>generated SDK (TS, Python) or curl", 60, 140, 240, 70, EXT)
con = p.box("<b>Developer console</b> (React)<br>uses the TypeScript SDK", 60, 300, 240, 70, OURS)
doc = p.box("<b>API reference</b><br>Redoc, built from the contract", 60, 440, 240, 60, OURS)
kong = p.box("<b>Kong 3.9</b> (DB-less)<br>routes, size cap, Request-Id,<br>CORS, per-IP ceiling, metrics", 400, 200, 260, 100, OURS)
api = p.box("<b>API</b> (Spring Boot 4, Java 21)<br>API key filter, OAuth2 server (JWT),<br>plan token bucket, shipments v1/v2,<br>idempotency, problem+json", 760, 180, 320, 120, OURS)
dis = p.box("<b>Webhook dispatcher</b><br>SKIP LOCKED claim + lease,<br>parallel sends, retries 10 s to 1 h", 760, 400, 320, 90, OURS)
sim = p.box("<b>Carrier simulator</b><br>advances statuses (local only)", 760, 620, 320, 60, INFRA)
pg = p.db("PostgreSQL 17<br>accounts, keys, clients,<br>shipments, idempotency,<br>events, deliveries", 1180, 200, 200, 120)
rd = p.redis("Redis: token buckets", 1300, 90)
rx = p.box("<b>Customer receiver</b>", 1180, 520, 140, 50, EXT)
p.arrow(cli, kong, "HTTPS")
p.arrow(con, kong, "")
p.arrow(kong, api, "HTTP")
p.arrow(api, pg, "JDBC")
p.arrow(api, rd, "Lua EVAL", points=[(1120, 200), (1120, 117)])
p.arrow(api, dis, "outbox rows", dashed=True)
p.arrow(dis, pg, "claim / mark", points=[(1240, 445)])
p.arrow(dis, rx, "POST signed", points=[(920, 545)])
p.arrow(sim, pg, "status + events", points=[(1350, 650), (1350, 320)])
p.legend(60, 640)
pages.append(p)

# ---------- 3. Deployment ----------
p = Page("dep", "3 Deployment (AWS)", 1500, 820)
p.title("Deployment (AWS, Terraform)", "WAF and ALB in public subnets; Kong and the API on Fargate in private subnets; data in isolated subnets")
cust = p.box("<b>Customers</b><br>api.&lt;domain&gt;<br>developers.&lt;domain&gt;", 40, 200, 220, 70, EXT)
rx = p.box("<b>Customer webhook receivers</b><br>https, public addresses only", 40, 520, 220, 70, EXT)
cloud = p.aws_group("cloud", "AWS account (eu-west-1)", 300, 90, 1170, 700, "#232F3E")
vpc = p.aws_group("vpc", "VPC 10.90.0.0/16, 3 AZs: public, private, isolated data subnets", 470, 130, 980, 500, "#8C4FFF")
waf = p.aws("waf", "WAF<br>AWS common rules<br>+ per-IP ceiling", 340, 210, AWS_SEC)
cf = p.aws("cloudfront", "CloudFront + S3<br>docs and console", 340, 660, AWS_NET)
alb = p.aws("application_load_balancer", "ALB, TLS 1.3<br>drops invalid headers", 520, 210, AWS_NET)
kong = p.aws("ecs", "Fargate: Kong<br>2 to 10 tasks", 740, 210, AWS_COMPUTE)
api = p.aws("ecs", "Fargate: API<br>3 to 20 (CPU 60%)", 980, 210, AWS_COMPUTE)
rds = p.aws("rds", "RDS PostgreSQL 17<br>Multi-AZ", 1240, 160, AWS_DB)
red = p.aws("elasticache_for_redis", "ElastiCache Valkey<br>2 nodes, TLS", 1240, 330, AWS_DB)
cm = p.aws("cloud_map", "Cloud Map<br>api.lanefield.internal", 740, 310, AWS_NET)
nat = p.aws("nat_gateway", "NAT per AZ<br>fixed egress IPs", 520, 470, AWS_NET)
sec = p.aws("secrets_manager", "Secrets Manager<br>DB, admin token, JWK", 980, 470, AWS_SEC)
cw = p.aws("cloudwatch_2", "CloudWatch alarms<br>5xx, p99, failed webhooks", 1240, 470, AWS_MGMT)
ecr = p.aws("ecr", "ECR<br>api, kong images", 740, 660, AWS_COMPUTE)
p.arrow(cust, waf, "HTTPS")
p.arrow(waf, alb, "")
p.arrow(alb, kong, ":8000")
p.arrow(kong, api, ":8080")
p.arrow(kong, cm, "resolve", dashed=True)
p.arrow(api, rds, "")
p.arrow(api, red, "", points=[(1100, 237), (1100, 357)])
p.arrow(api, sec, "", dashed=True)
p.arrow(api, nat, "webhooks", points=[(1007, 435), (547, 435)])
p.arrow(nat, rx, "signed POST")
pages.append(p)

# ---------- 4. Data flow ----------
p = Page("df", "4 Data flow", 1500, 700)
p.title("Data flow", "A create request, from key to webhook")
nodes = [("request + X-API-Key<br>+ Idempotency-Key", EXT), ("Kong: route, Request-Id", OURS), ("key prefix lookup,<br>SHA-256 compare", OURS), ("plan bucket in Redis<br>(RateLimit headers)", OURS), ("validate body<br>(contract rules)", OURS),
         ("idempotency row<br>key + body hash", DATA), ("shipment row", DATA), ("event + delivery rows<br>(same transaction)", DATA), ("signed POST<br>to receiver", EXT), ("delivery state<br>visible at /v2/events", DATA)]
ids = []
for i, (lbl, c) in enumerate(nodes):
    ids.append(p.box(lbl, 40 + (i % 5) * 285, 140 if i < 5 else 380, 200, 70, c))
for a, b, lbl in [(0, 1, ""), (1, 2, ""), (2, 3, "account, plan"), (3, 4, "allowed"), (4, 5, "new key"), (5, 6, ""), (6, 7, "outbox"), (7, 8, "dispatcher"), (8, 9, "2xx or retry")]:
    p.arrow(ids[a], ids[b], lbl)
pages.append(p)

# ---------- 5. Sequence ----------
p = Page("seq", "5 Sequence: create a shipment", 1600, 980)
p.title("Sequence: create a shipment and get its webhooks (failure paths in red)", "")
cols = [("Client (SDK)", EXT), ("Kong", OURS), ("API", OURS), ("Redis", DATA), ("Postgres", DATA), ("Receiver", EXT)]
xs = lifelines(p, cols, gap=250, height=860)
y = 160
for a, b, t, c in [
    (0, 1, "POST /v2/shipments, X-API-Key, Idempotency-Key", "#212529"),
    (1, 2, "forward + Request-Id", "#212529"),
    (2, 4, "key by prefix, compare hash", "#212529"),
    (2, 3, "EVAL token bucket (plan)", "#212529"),
    (3, 2, "empty: 429 + Retry-After", RED),
    (2, 4, "BEGIN: idempotency key, shipment, event, delivery; COMMIT", "#212529"),
    (2, 0, "201 shipment (RateLimit headers)", "#212529"),
    (0, 2, "timeout, same key + body: stored 200 replay", "#212529"),
    (0, 2, "same key, other body: 409 problem+json", RED),
    (2, 4, "dispatcher: claim due rows SKIP LOCKED, lease 60 s", "#212529"),
    (2, 5, "POST t=..,v1=HMAC", "#212529"),
    (5, 2, "500 or 5 s timeout: retry in 10 s, doubling", RED),
    (2, 5, "retry, 200", "#212529"),
    (2, 4, "delivered; after 8 failures: failed, redeliver by API", "#212529"),
]:
    msg(p, xs, a, b, t, y, c)
    y += 52
pages.append(p)

# ---------- 6. Use cases ----------
p = Page("uc", "6 Use cases", 1300, 760)
p.title("Use cases", "")
p.group("Developer platform", 330, 90, 620, 630, OURS, dashed=False)
u1 = p.person("Customer developer", 120, 200)
u2 = p.person("Customer system", 120, 470)
u3 = p.person("Lanefield ops", 1080, 330)
ucs = ["Read the reference, get an SDK", "Get an API key or OAuth2 client", "Create, list, cancel shipments", "Register a webhook endpoint", "Receive signed events, redeliver", "Keep calling v1 until the sunset", "Onboard an account, set the plan", "Watch errors, latency, failed webhooks"]
uid = [p.add("ellipse;html=1;whiteSpace=wrap;fillColor=#E7F5FF;strokeColor=#1971C2;fontSize=11;", t, 470, 115 + i * 74, 300, 50) for i, t in enumerate(ucs)]
for a, i in [(u1, 0), (u1, 1), (u1, 3), (u2, 2), (u2, 4), (u2, 5), (u3, 6), (u3, 7)]:
    p.line(a, uid[i])
pages.append(p)

# ---------- 7. Modules ----------
p = Page("mod", "7 Modules", 1500, 720)
p.title("Modules (Java package dev.lanefield.api)", "")
mods = [("auth", "accounts, API key filter, OAuth2 server,<br>plan rate limit filter, security chains"), ("shipments", "create, list (cursor), cancel,<br>v1 and v2 shapes, simulator"), ("webhooks", "outbox events, dispatcher, signature,<br>URL policy, endpoints API"),
        ("support", "ids, idempotency, problem+json,<br>Text rule, strict JSON, Tomcat valve"), ("web", "deprecation headers, admin onboarding"), ("db/migration", "Flyway V1 schema")]
for i, (n_, d) in enumerate(mods):
    p.box(f"<b>{n_}</b><br>{d}", 60 + (i % 3) * 460, 130 + (i // 3) * 140, 420, 90, OURS)
p.box("<b>contracts/openapi.yaml</b><br>source of truth", 60, 450, 420, 70, INFRA)
p.box("<b>sdks/</b> TypeScript + Python, generated", 520, 450, 420, 70, INFRA)
p.box("<b>scripts/verify.sh</b><br>smoke, Schemathesis, k6", 980, 450, 420, 70, INFRA)
pages.append(p)

# ---------- 8. ERD ----------
p = Page("erd", "8 ERD", 1800, 760)
p.title("ERD (PostgreSQL)", "Every customer table hangs off accounts; deliveries join an event to an endpoint")
a = p.table("accounts", ["id PK", "name", "plan CHECK free|pro", "created_at"], 760, 90, w=280)
kids = [
    ("api_keys", ["id PK", "account_id FK", "prefix UNIQUE (16)", "sha256", "revoked_at"], 40, 240),
    ("account_clients", ["client_id PK", "account_id FK", "(oauth2_registered_client:", "Spring Authorization Server schema)"], 310, 250),
    ("shipments", ["id PK", "account_id FK", "reference, status CHECK", "origin, destination jsonb", "weight_grams CHECK > 0", "weight_unit, tracking_number", "index (account_id, created_at, id)"], 600, 280),
    ("idempotency_keys", ["account_id + key PK", "request_hash", "status, response jsonb", "created_at (kept 24 h)"], 920, 260),
    ("webhook_endpoints", ["id PK", "account_id FK", "url, secret", "events text[]", "active"], 1220, 250),
    ("events", ["id PK", "account_id FK", "type", "data jsonb", "created_at"], 1510, 250),
]
ids = {}
for name, fields, x, w in kids:
    ids[name] = p.table(name, fields, x, 300, w=w)
    p.arrow(ids[name], a, "n:1", points=[(x + w / 2, 250), (900, 250)])
d = p.table("webhook_deliveries", ["id PK", "event_id FK", "endpoint_id FK", "status CHECK", "attempts, next_attempt_at", "last_status, last_error", "index (status, next_attempt_at)"], 1360, 540, w=300)
p.arrow(d, ids["webhook_endpoints"], "n:1", points=[(1420, 500), (1345, 500)])
p.arrow(d, ids["events"], "n:1", points=[(1600, 500), (1635, 500)])
pages.append(p)

# ---------- 9. State machines ----------
p = Page("sm", "9 State machines", 1500, 680)
p.title("A shipment (top) and a webhook delivery (bottom)", "")
d0 = p.dot(40, 165)
cr = p.state("created", 90, 150)
pu = p.state("picked_up", 290, 150)
it = p.state("in_transit", 490, 150)
od = p.state("out_for_delivery", 690, 150)
dl = p.state("delivered", 900, 150, DATA)
cx = p.state("cancelled", 290, 270, RED)
p.arrow(d0, cr, "")
p.arrow(cr, pu, "")
p.arrow(pu, it, "")
p.arrow(it, od, "")
p.arrow(od, dl, "")
p.arrow(cr, cx, "cancel", points=[(165, 295)])
p.text("v1 shows picked_up, in_transit and out_for_delivery as in_transit", 90, 350, 600, 24)
e0 = p.dot(40, 465)
pe = p.state("pending", 90, 450)
sd = p.state("sending (leased 60 s)", 300, 450)
ok = p.state("delivered", 560, 400, DATA)
rt = p.state("pending, retry in<br>10 s x 2^n, max 1 h", 560, 510)
fl = p.state("failed (after 8)", 820, 510, RED)
p.arrow(e0, pe, "")
p.arrow(pe, sd, "due, claimed")
p.arrow(sd, ok, "2xx")
p.arrow(sd, rt, "non-2xx, timeout, blocked URL", color=RED)
p.arrow(rt, sd, "due", dashed=True, points=[(635, 600), (375, 600)])
p.arrow(rt, fl, "8th failure", color=RED)
p.arrow(fl, pe, "POST /redeliver", dashed=True, points=[(895, 640), (165, 640)])
pages.append(p)

OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text('<mxfile host="generate_diagrams.py">' + "".join(pg.xml() for pg in pages) + "</mxfile>\n", encoding="utf-8")
print(f"{OUT}: {len(pages)} pages")
