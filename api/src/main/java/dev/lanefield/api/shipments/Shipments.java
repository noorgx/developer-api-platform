package dev.lanefield.api.shipments;

import dev.lanefield.api.support.Ids;
import dev.lanefield.api.support.Problems;
import dev.lanefield.api.webhooks.Events;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class Shipments {
    public static final List<String> FLOW = List.of("created", "picked_up", "in_transit", "out_for_delivery", "delivered");
    private final JdbcClient db;
    private final ObjectMapper json;
    private final Events events;

    public Shipments(JdbcClient db, ObjectMapper json, Events events) {
        this.db = db;
        this.json = json;
        this.events = events;
    }

    public record Row(String id, String accountId, String reference, String status, Map<?, ?> origin, Map<?, ?> destination, int weightGrams, String weightUnit, String tracking, OffsetDateTime created, OffsetDateTime updated) {}

    /** Stored in whole grams; anything lighter than a gram is billed as one (carrier minimum). */
    static int grams(double value, String unit) {
        return (int) Math.max(1, Math.round(switch (unit) {
            case "kg" -> value * 1000;
            case "lb" -> value * 453.59237;
            default -> value;
        }));
    }

    static double inUnit(int grams, String unit) {
        double v = switch (unit) {
            case "kg" -> grams / 1000.0;
            case "lb" -> grams / 453.59237;
            default -> grams;
        };
        return Math.round(v * 1000) / 1000.0;
    }

    private Row map(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new Row(rs.getString("id"), rs.getString("account_id"), rs.getString("reference"), rs.getString("status"),
                json.readValue(rs.getString("origin"), Map.class), json.readValue(rs.getString("destination"), Map.class),
                rs.getInt("weight_grams"), rs.getString("weight_unit"), rs.getString("tracking_number"),
                rs.getObject("created_at", OffsetDateTime.class), rs.getObject("updated_at", OffsetDateTime.class));
    }

    @Transactional
    public Row create(String accountId, ShipmentCreate in) {
        String id = Ids.of("shp");
        String tracking = "LF" + (100_000_000L + Math.abs(id.hashCode() % 900_000_000L)) + in.destination().country();
        db.sql("""
                INSERT INTO shipments (id, account_id, reference, status, origin, destination, weight_grams, weight_unit, tracking_number)
                VALUES (?, ?, ?, 'created', ?::jsonb, ?::jsonb, ?, ?, ?)""")
                .params(id, accountId, in.reference(), json.writeValueAsString(in.origin()), json.writeValueAsString(in.destination()),
                        grams(in.weight().value(), in.weight().unit()), in.weight().unit(), tracking)
                .update();
        Row r = get(accountId, id);
        events.emit(accountId, "shipment.created", v2(r));
        return r;
    }

    public Row get(String accountId, String id) {
        return db.sql("SELECT * FROM shipments WHERE account_id = ? AND id = ?").params(accountId, id)
                .query((rs, n) -> map(rs)).optional().orElseThrow(() -> Problems.notFound("shipment " + id));
    }

    /** Newest first; the cursor is the last id of the previous page. */
    public Map<String, Object> list(String accountId, int limit, String startingAfter, String status) {
        String sql = """
                SELECT * FROM shipments s WHERE account_id = :a
                  AND (:after::text IS NULL OR (s.created_at, s.id) < (SELECT created_at, id FROM shipments WHERE id = :after AND account_id = :a))
                  AND (:status::text IS NULL OR s.status = :status)
                ORDER BY s.created_at DESC, s.id DESC LIMIT :n""";
        List<Row> rows = db.sql(sql).param("a", accountId).param("after", startingAfter).param("status", status).param("n", limit + 1)
                .query((rs, n) -> map(rs)).list();
        boolean more = rows.size() > limit;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("object", "list");
        out.put("data", rows.stream().limit(limit).map(Shipments::v2).toList());
        out.put("has_more", more);
        return out;
    }

    @Transactional
    public Row cancel(String accountId, String id) {
        int n = db.sql("UPDATE shipments SET status = 'cancelled', updated_at = now() WHERE account_id = ? AND id = ? AND status = 'created'")
                .params(accountId, id).update();
        Row r = get(accountId, id);
        if (n == 0 && !r.status().equals("cancelled")) {
            throw Problems.conflict("not-cancellable", "Shipment is " + r.status() + "; only a shipment not yet picked up can be cancelled.");
        }
        if (n == 1) events.emit(accountId, "shipment.cancelled", v2(r));
        return r;
    }

    /** Moves a shipment one step along the flow (the carrier side; driven by the simulator locally). */
    @Transactional
    public boolean advance(String id) {
        Row r = db.sql("SELECT * FROM shipments WHERE id = ? FOR UPDATE SKIP LOCKED").param(id).query((rs, n) -> map(rs)).optional().orElse(null);
        if (r == null) return false;
        int i = FLOW.indexOf(r.status());
        if (i < 0 || i == FLOW.size() - 1) return false;
        String next = FLOW.get(i + 1);
        db.sql("UPDATE shipments SET status = ?, updated_at = now() WHERE id = ?").params(next, id).update();
        Row moved = get(r.accountId(), id);
        events.emit(r.accountId(), next.equals("delivered") ? "shipment.delivered" : "shipment.updated", v2(moved));
        return true;
    }

    public static Map<String, Object> v2(Row r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.id());
        m.put("object", "shipment");
        m.put("reference", r.reference());
        m.put("status", r.status());
        m.put("origin", r.origin());
        m.put("destination", r.destination());
        m.put("weight", Map.of("value", inUnit(r.weightGrams(), r.weightUnit()), "unit", r.weightUnit()));
        m.put("tracking_number", r.tracking());
        m.put("created_at", r.created().toString());
        m.put("updated_at", r.updated().toString());
        return m;
    }

    /** The deprecated v1 shape: grams, and fewer statuses. */
    public static Map<String, Object> v1(Row r) {
        String status = switch (r.status()) {
            case "picked_up", "out_for_delivery" -> "in_transit";
            default -> r.status();
        };
        return Map.of("id", r.id(), "reference", r.reference(), "status", status, "weight_grams", r.weightGrams(), "created_at", r.created().toString());
    }
}
