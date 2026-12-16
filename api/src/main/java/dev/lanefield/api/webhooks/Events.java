package dev.lanefield.api.webhooks;

import dev.lanefield.api.support.Ids;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * Writes an event and one delivery row per subscribed endpoint, in the caller's transaction: the
 * outbox pattern, so a shipment change and its webhooks commit together or not at all.
 */
@Service
public class Events {
    private final JdbcClient db;
    private final ObjectMapper json;

    public Events(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    public String emit(String accountId, String type, Map<String, Object> data) {
        String id = Ids.of("evt");
        db.sql("INSERT INTO events (id, account_id, type, data) VALUES (?, ?, ?, ?::jsonb)").params(id, accountId, type, json.writeValueAsString(data)).update();
        db.sql("""
                INSERT INTO webhook_deliveries (event_id, endpoint_id)
                SELECT ?, id FROM webhook_endpoints WHERE account_id = ? AND active AND ? = ANY(events)""")
                .params(id, accountId, type)
                .update();
        return id;
    }
}
