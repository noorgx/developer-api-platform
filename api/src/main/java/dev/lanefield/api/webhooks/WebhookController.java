package dev.lanefield.api.webhooks;

import dev.lanefield.api.auth.Account;
import dev.lanefield.api.support.Ids;
import dev.lanefield.api.support.Idempotency;
import dev.lanefield.api.support.Problems;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

@RestController
@Validated
public class WebhookController {
    private final JdbcClient db;
    private final Idempotency idempotency;
    private final ObjectMapper json;
    private final UrlPolicy urls;

    public WebhookController(JdbcClient db, Idempotency idempotency, ObjectMapper json, UrlPolicy urls) {
        this.db = db;
        this.idempotency = idempotency;
        this.json = json;
        this.urls = urls;
    }

    public record EndpointCreate(
            @NotNull @Pattern(regexp = "^https?://[^\\x00-\\x20\\x7F]+$") @Size(max = 500) String url,
            @NotEmpty List<@Pattern(regexp = "^shipment\\.(created|updated|delivered|cancelled)$") String> events) {}

    @PostMapping("/v2/webhook_endpoints")
    ResponseEntity<Object> create(@AuthenticationPrincipal Account a, @RequestHeader(value = "Idempotency-Key", required = false) String key, @Valid @RequestBody EndpointCreate body) {
        String bad = urls.problem(body.url());
        if (bad != null) throw new Problems.ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "validation", "url: " + bad);
        return idempotency.run(a.id(), key, body, () -> {
            String id = Ids.of("we");
            String secret = "whsec_" + Ids.random(32);
            db.sql("INSERT INTO webhook_endpoints (id, account_id, url, secret, events) VALUES (?, ?, ?, ?, ?)")
                    .params(id, a.id(), body.url(), secret, body.events().toArray(String[]::new))
                    .update();
            Map<String, Object> out = endpoint(id, a.id());
            out.put("secret", secret);
            return ResponseEntity.status(HttpStatus.CREATED).body(out);
        });
    }

    private Map<String, Object> endpoint(String id, String accountId) {
        return db.sql("SELECT id, url, events, active, to_char(created_at AT TIME ZONE 'UTC', 'YYYY-MM-DD\"T\"HH24:MI:SS.US\"Z\"') AS created FROM webhook_endpoints WHERE id = ? AND account_id = ?").params(id, accountId)
                .query((rs, n) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getString("id"));
                    m.put("url", rs.getString("url"));
                    m.put("events", List.of((String[]) rs.getArray("events").getArray()));
                    m.put("active", rs.getBoolean("active"));
                    m.put("created_at", rs.getString("created"));
                    return m;
                }).single();
    }

    @GetMapping("/v2/webhook_endpoints")
    Map<String, Object> list(@AuthenticationPrincipal Account a) {
        List<String> ids = db.sql("SELECT id FROM webhook_endpoints WHERE account_id = ? ORDER BY created_at").param(a.id()).query(String.class).list();
        return Map.of("data", ids.stream().map(id -> endpoint(id, a.id())).toList());
    }

    @GetMapping("/v2/events")
    Map<String, Object> events(@AuthenticationPrincipal Account a, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        List<Map<String, Object>> rows = db.sql("""
                SELECT ev.id, ev.type, to_char(ev.created_at AT TIME ZONE 'UTC', 'YYYY-MM-DD\"T\"HH24:MI:SS.US\"Z\"') AS created, ev.data::text AS data,
                       count(d.*) FILTER (WHERE d.status = 'delivered') AS delivered,
                       count(d.*) FILTER (WHERE d.status = 'pending') AS pending,
                       count(d.*) FILTER (WHERE d.status = 'failed') AS failed
                FROM events ev LEFT JOIN webhook_deliveries d ON d.event_id = ev.id
                WHERE ev.account_id = ? GROUP BY ev.id ORDER BY ev.created_at DESC LIMIT ?""")
                .params(a.id(), limit)
                .query((rs, n) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getString("id"));
                    m.put("type", rs.getString("type"));
                    m.put("created_at", rs.getString("created"));
                    m.put("data", json.readValue(rs.getString("data"), Map.class));
                    m.put("deliveries", Map.of("delivered", rs.getInt("delivered"), "pending", rs.getInt("pending"), "failed", rs.getInt("failed")));
                    return m;
                }).list();
        return Map.of("data", rows);
    }

    @PostMapping("/v2/events/{id}/redeliver")
    ResponseEntity<Void> redeliver(@AuthenticationPrincipal Account a, @PathVariable String id) {
        int found = db.sql("SELECT count(*) FROM events WHERE id = ? AND account_id = ?").params(id, a.id()).query(Integer.class).single();
        if (found == 0) throw Problems.notFound("event " + id);
        db.sql("""
                INSERT INTO webhook_deliveries (event_id, endpoint_id)
                SELECT ev.id, e.id FROM events ev JOIN webhook_endpoints e ON e.account_id = ev.account_id AND e.active AND ev.type = ANY(e.events)
                WHERE ev.id = ?""").param(id).update();
        return ResponseEntity.accepted().build();
    }
}
