import { useCallback, useEffect, useMemo, useState } from "react";
import { BookOpen, KeyRound, Package, RefreshCw, Send, Webhook } from "lucide-react";
import { Configuration, ResponseError, ShipmentsApi, WebhooksApi, type Event, type Shipment, type WebhookEndpoint } from "@lanefield/freight";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";

type Limit = { limit: string; remaining: string; reset: string; requestId: string };
const STATUS: Record<string, string> = {
  created: "bg-slate-100 text-slate-700",
  picked_up: "bg-blue-50 text-blue-700",
  in_transit: "bg-blue-50 text-blue-700",
  out_for_delivery: "bg-amber-50 text-amber-800",
  delivered: "bg-green-50 text-green-700",
  cancelled: "bg-red-50 text-red-700",
};
const when = (d: Date) => d.toLocaleString(undefined, { month: "short", day: "numeric", hour: "2-digit", minute: "2-digit", second: "2-digit" });
const uuid = () => crypto.randomUUID();

async function problem(e: unknown): Promise<string> {
  if (e instanceof ResponseError) {
    const p = await e.response.json().catch(() => null);
    return `${e.response.status} ${p?.title ?? ""}: ${p?.detail ?? ""}${p?.errors ? " (" + p.errors.map((x: { field: string }) => x.field).join(", ") + ")" : ""}`;
  }
  return String(e);
}

export default function App() {
  const [key, setKey] = useState(() => sessionStorage.getItem("lf_key") ?? "");
  const [draft, setDraft] = useState(key);
  const [tab, setTab] = useState("shipments");
  const [shipments, setShipments] = useState<Shipment[]>([]);
  const [events, setEvents] = useState<Event[]>([]);
  const [endpoints, setEndpoints] = useState<WebhookEndpoint[]>([]);
  const [limit, setLimit] = useState<Limit | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [hookUrl, setHookUrl] = useState("http://webhook-sink:8099/hook");

  const apis = useMemo(() => {
    const cfg = new Configuration({ basePath: window.location.origin, apiKey: () => key });
    return { shipments: new ShipmentsApi(cfg), webhooks: new WebhooksApi(cfg) };
  }, [key]);

  const track = (r: { raw: Response }) =>
    setLimit({
      limit: r.raw.headers.get("RateLimit-Limit") ?? "-",
      remaining: r.raw.headers.get("RateLimit-Remaining") ?? "-",
      reset: r.raw.headers.get("RateLimit-Reset") ?? "-",
      requestId: r.raw.headers.get("Request-Id") ?? "-",
    });

  const load = useCallback(async () => {
    if (!key) return;
    try {
      const s = await apis.shipments.listShipmentsRaw({ limit: 50 });
      track(s);
      setShipments((await s.value()).data);
      setEvents((await apis.webhooks.listEvents({ limit: 50 })).data);
      setEndpoints((await apis.webhooks.listWebhookEndpoints()).data);
      setMessage(null);
    } catch (e) {
      setMessage(await problem(e));
    }
  }, [apis, key]);

  useEffect(() => {
    load();
    const t = setInterval(load, 3000);
    return () => clearInterval(t);
  }, [load]);

  const create = async () => {
    try {
      const r = await apis.shipments.createShipmentRaw({
        idempotencyKey: uuid(),
        shipmentCreate: {
          reference: `ORD-${Math.floor(Math.random() * 9000) + 1000}`,
          origin: { name: "Lanefield Leeds Hub", line1: "1 Dock Road", city: "Leeds", postalCode: "LS1 4AP", country: "GB" },
          destination: { name: "B Store", line1: "9 High Street", city: "York", postalCode: "YO1 7HH", country: "GB" },
          weight: { value: 2.5, unit: "kg" },
        },
      });
      track(r);
      setMessage(`Created ${(await r.value()).id} (${r.raw.status})`);
      load();
    } catch (e) {
      setMessage(await problem(e));
    }
  };

  const addEndpoint = async () => {
    try {
      const ep = await apis.webhooks.createWebhookEndpoint({
        idempotencyKey: uuid(),
        webhookEndpointCreate: { url: hookUrl, events: ["shipment.created", "shipment.updated", "shipment.delivered", "shipment.cancelled"] },
      });
      setMessage(`Endpoint ${ep.id} added. Signing secret (shown once): ${ep.secret}`);
      load();
    } catch (e) {
      setMessage(await problem(e));
    }
  };

  const redeliver = async (id: string) => {
    try {
      await apis.webhooks.redeliverEvent({ id });
      setMessage(`Redelivery of ${id} queued`);
      load();
    } catch (e) {
      setMessage(await problem(e));
    }
  };

  const save = () => {
    sessionStorage.setItem("lf_key", draft.trim());
    setKey(draft.trim());
  };

  const delivered = events.reduce((n, e) => n + e.deliveries.delivered, 0);
  const failed = events.reduce((n, e) => n + e.deliveries.failed, 0);

  return (
    <div className="min-h-screen bg-muted/30">
      <header className="border-b bg-background">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-6 py-3">
          <div>
            <div className="text-sm font-semibold">Lanefield developer console</div>
            <div className="text-xs text-muted-foreground">Freight API v2 · showcase, fictional company</div>
          </div>
          <div className="flex items-center gap-2">
            <KeyRound className="size-4 text-muted-foreground" />
            <Input className="h-8 w-80 font-mono text-xs" type="password" placeholder="lf_test_..." value={draft} onChange={(e) => setDraft(e.target.value)} aria-label="API key" />
            <Button size="sm" onClick={save}>Use key</Button>
            <Button size="sm" variant="outline" onClick={() => window.open("/docs/index.html", "_blank", "noopener")}>
              <BookOpen className="size-4" /> API reference
            </Button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl space-y-4 px-6 py-6">
        <div className="grid grid-cols-4 gap-4">
          <Card><CardHeader><CardDescription>Shipments</CardDescription><CardTitle className="text-2xl tabular-nums">{shipments.length}</CardTitle></CardHeader></Card>
          <Card><CardHeader><CardDescription>Webhooks delivered</CardDescription><CardTitle className="text-2xl tabular-nums">{delivered}</CardTitle></CardHeader></Card>
          <Card><CardHeader><CardDescription>Webhooks failed</CardDescription><CardTitle className="text-2xl tabular-nums">{failed}</CardTitle></CardHeader></Card>
          <Card>
            <CardHeader>
              <CardDescription>Rate limit (last request)</CardDescription>
              <CardTitle className="text-2xl tabular-nums">{limit ? `${limit.remaining} / ${limit.limit}` : "-"}</CardTitle>
            </CardHeader>
            <CardContent className="-mt-3 truncate font-mono text-[11px] text-muted-foreground">{limit ? `reset ${limit.reset}s · ${limit.requestId}` : "no request yet"}</CardContent>
          </Card>
        </div>

        {message && <div className="rounded-md border bg-background px-3 py-2 font-mono text-xs">{message}</div>}

        <div className="flex items-center justify-between">
          <Tabs value={tab} onValueChange={setTab}>
            <TabsList>
              <TabsTrigger value="shipments"><Package className="size-4" /> Shipments</TabsTrigger>
              <TabsTrigger value="events"><Send className="size-4" /> Events</TabsTrigger>
              <TabsTrigger value="webhooks"><Webhook className="size-4" /> Webhook endpoints</TabsTrigger>
            </TabsList>
          </Tabs>
          <div className="flex gap-2">
            <Button size="sm" variant="outline" onClick={load}><RefreshCw className="size-4" /> Refresh</Button>
            {tab === "shipments" && <Button size="sm" onClick={create} disabled={!key}>Create test shipment</Button>}
          </div>
        </div>

        {tab === "shipments" && (
          <Card>
            <Table>
              <TableHeader><TableRow><TableHead>ID</TableHead><TableHead>Reference</TableHead><TableHead>Route</TableHead><TableHead>Weight</TableHead><TableHead>Tracking</TableHead><TableHead>Status</TableHead><TableHead>Updated</TableHead></TableRow></TableHeader>
              <TableBody>
                {shipments.map((s) => (
                  <TableRow key={s.id}>
                    <TableCell className="font-mono text-xs">{s.id}</TableCell>
                    <TableCell>{s.reference}</TableCell>
                    <TableCell className="text-sm">{s.origin.city} to {s.destination.city}</TableCell>
                    <TableCell className="tabular-nums">{s.weight.value} {s.weight.unit}</TableCell>
                    <TableCell className="font-mono text-xs">{s.trackingNumber}</TableCell>
                    <TableCell><Badge variant="outline" className={`border-0 ${STATUS[s.status] ?? ""}`}>{s.status.replaceAll("_", " ")}</Badge></TableCell>
                    <TableCell className="text-sm text-muted-foreground">{when(s.updatedAt)}</TableCell>
                  </TableRow>
                ))}
                {!shipments.length && <TableRow><TableCell colSpan={7} className="py-8 text-center text-muted-foreground">{key ? "No shipments yet" : "Paste an API key to start"}</TableCell></TableRow>}
              </TableBody>
            </Table>
          </Card>
        )}

        {tab === "events" && (
          <Card>
            <Table>
              <TableHeader><TableRow><TableHead>Event</TableHead><TableHead>Type</TableHead><TableHead>Shipment</TableHead><TableHead>Delivered</TableHead><TableHead>Pending</TableHead><TableHead>Failed</TableHead><TableHead>Created</TableHead><TableHead /></TableRow></TableHeader>
              <TableBody>
                {events.map((e) => (
                  <TableRow key={e.id}>
                    <TableCell className="font-mono text-xs">{e.id}</TableCell>
                    <TableCell>{e.type}</TableCell>
                    <TableCell className="font-mono text-xs">{String((e.data as { id?: string }).id ?? "")}</TableCell>
                    <TableCell className="tabular-nums text-green-700">{e.deliveries.delivered}</TableCell>
                    <TableCell className="tabular-nums">{e.deliveries.pending}</TableCell>
                    <TableCell className={`tabular-nums ${e.deliveries.failed ? "text-red-700" : ""}`}>{e.deliveries.failed}</TableCell>
                    <TableCell className="text-sm text-muted-foreground">{when(e.createdAt)}</TableCell>
                    <TableCell><Button size="sm" variant="ghost" onClick={() => redeliver(e.id)}>Redeliver</Button></TableCell>
                  </TableRow>
                ))}
                {!events.length && <TableRow><TableCell colSpan={8} className="py-8 text-center text-muted-foreground">No events yet</TableCell></TableRow>}
              </TableBody>
            </Table>
          </Card>
        )}

        {tab === "webhooks" && (
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Endpoints</CardTitle>
              <CardDescription>Every delivery is signed: Lanefield-Signature: t=&lt;unix&gt;,v1=HMAC-SHA256(secret, "t.body"). Retries back off from 10 s to 1 h, 8 attempts.</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex gap-2">
                <Input className="font-mono text-xs" value={hookUrl} onChange={(e) => setHookUrl(e.target.value)} aria-label="Endpoint URL" />
                <Button onClick={addEndpoint} disabled={!key}>Add endpoint</Button>
              </div>
              <Table>
                <TableHeader><TableRow><TableHead>ID</TableHead><TableHead>URL</TableHead><TableHead>Events</TableHead><TableHead>Active</TableHead><TableHead>Created</TableHead></TableRow></TableHeader>
                <TableBody>
                  {endpoints.map((w) => (
                    <TableRow key={w.id}>
                      <TableCell className="font-mono text-xs">{w.id}</TableCell>
                      <TableCell className="font-mono text-xs">{w.url}</TableCell>
                      <TableCell className="text-xs">{w.events.join(", ")}</TableCell>
                      <TableCell>{w.active ? <Badge variant="outline" className="border-0 bg-green-50 text-green-700">active</Badge> : <Badge variant="outline">off</Badge>}</TableCell>
                      <TableCell className="text-sm text-muted-foreground">{when(w.createdAt)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        )}
      </main>
    </div>
  );
}
