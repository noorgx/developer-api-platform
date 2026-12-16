package dev.lanefield.api.support;

import java.util.Map;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Idempotency-Key: the first request with a key does the work and stores its response; a retry with
 * the same key and body gets the stored response (200); the same key with a different body is 409.
 * The key row is inserted first, inside the transaction, so two concurrent retries cannot both run.
 */
@Service
public class Idempotency {
    private final JdbcClient db;
    private final ObjectMapper json;

    public Idempotency(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Transactional
    public ResponseEntity<Object> run(String accountId, String key, Object body, Supplier<ResponseEntity<Object>> work) {
        if (key == null || key.length() < 8 || key.length() > 100) {
            throw new Problems.ApiException(HttpStatus.BAD_REQUEST, "idempotency-key", "Idempotency-Key header (8 to 100 characters) is required on POST.");
        }
        String hash = Integer.toHexString(json.writeValueAsString(body == null ? Map.of() : body).hashCode());
        int inserted = db.sql("INSERT INTO idempotency_keys (account_id, key, request_hash) VALUES (?, ?, ?) ON CONFLICT DO NOTHING")
                .params(accountId, key, hash)
                .update();
        if (inserted == 0) {
            var row = db.sql("SELECT request_hash, status_code, response::text AS response FROM idempotency_keys WHERE account_id = ? AND key = ? FOR UPDATE")
                    .params(accountId, key)
                    .query((rs, n) -> new String[] {rs.getString("request_hash"), rs.getString("status_code"), rs.getString("response")})
                    .single();
            if (!row[0].equals(hash)) {
                throw Problems.conflict("idempotency-mismatch", "This Idempotency-Key was used with a different request body.");
            }
            if (row[1] == null) {
                throw Problems.conflict("idempotency-in-progress", "A request with this Idempotency-Key is still running; retry shortly.");
            }
            return ResponseEntity.ok().header("Idempotent-Replayed", "true").body(json.readValue(row[2], Object.class));
        }
        ResponseEntity<Object> res = work.get();
        db.sql("UPDATE idempotency_keys SET status_code = ?, response = ?::jsonb WHERE account_id = ? AND key = ?")
                .params(res.getStatusCode().value(), json.writeValueAsString(res.getBody()), accountId, key)
                .update();
        return res;
    }
}
