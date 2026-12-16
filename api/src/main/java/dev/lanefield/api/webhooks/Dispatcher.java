package dev.lanefield.api.webhooks;

import io.micrometer.core.instrument.MeterRegistry;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Sends due webhook deliveries. A short transaction claims up to 200 due rows with FOR UPDATE SKIP
 * LOCKED and leases them for 60 s (next_attempt_at moves forward), so several instances share the
 * work and a crashed instance's rows come back after the lease. Sends then run in parallel on
 * virtual threads with a 5 s timeout, outside any transaction, so one slow receiver cannot hold up
 * the others. A non-2xx or a timeout retries with backoff (10 s, doubling, capped at 1 hour) up to
 * 8 attempts, then the delivery is failed (redeliver by API).
 */
@Component
public class Dispatcher {
    static final int MAX_ATTEMPTS = 8;
    private static final Logger log = LoggerFactory.getLogger(Dispatcher.class);
    private final JdbcClient db;
    private final TransactionTemplate tx;
    private final MeterRegistry metrics;
    private final UrlPolicy urls;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).followRedirects(HttpClient.Redirect.NEVER).build();
    private final ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

    public Dispatcher(JdbcClient db, TransactionTemplate tx, MeterRegistry metrics, UrlPolicy urls) {
        this.db = db;
        this.tx = tx;
        this.metrics = metrics;
        this.urls = urls;
    }

    record Due(long id, String url, String secret, String eventId, String type, String data, String created, int attempts) {}

    static long backoffSeconds(int attempt) {
        return Math.min(3600, 10L << Math.min(attempt - 1, 20));
    }

    @Scheduled(fixedDelayString = "${webhooks.poll-ms:500}")
    public void tick() throws InterruptedException {
        List<Due> due = tx.execute(s -> {
            List<Due> rows = db.sql("""
                    SELECT d.id, e.url, e.secret, ev.id AS event_id, ev.type, ev.data::text AS data, to_char(ev.created_at AT TIME ZONE 'UTC', 'YYYY-MM-DD\"T\"HH24:MI:SS.US\"Z\"') AS created, d.attempts
                    FROM webhook_deliveries d JOIN webhook_endpoints e ON e.id = d.endpoint_id JOIN events ev ON ev.id = d.event_id
                    WHERE d.status = 'pending' AND d.next_attempt_at <= now()
                    ORDER BY d.next_attempt_at LIMIT 200 FOR UPDATE OF d SKIP LOCKED""")
                    .query((rs, n) -> new Due(rs.getLong("id"), rs.getString("url"), rs.getString("secret"), rs.getString("event_id"), rs.getString("type"),
                            rs.getString("data"), rs.getString("created"), rs.getInt("attempts")))
                    .list();
            if (!rows.isEmpty()) {
                db.sql("UPDATE webhook_deliveries SET next_attempt_at = now() + interval '60 seconds' WHERE id = ANY(?)")
                        .param(rows.stream().map(Due::id).toArray(Long[]::new))
                        .update();
            }
            return rows;
        });
        if (due == null || due.isEmpty()) return;
        List<Future<?>> running = new ArrayList<>();
        for (Due d : due) running.add(pool.submit(() -> send(d)));
        for (Future<?> f : running) {
            try {
                f.get();
            } catch (ExecutionException e) {
                log.warn("webhook send crashed", e.getCause());
            }
        }
    }

    private void send(Due d) {
        String body = "{\"id\":\"" + d.eventId() + "\",\"type\":\"" + d.type() + "\",\"created_at\":\"" + d.created() + "\",\"data\":" + d.data() + "}";
        long t = System.currentTimeMillis() / 1000;
        int status = 0;
        String error = null;
        String blocked = urls.problem(d.url());
        try {
            if (blocked != null) throw new IllegalStateException("blocked: " + blocked);
            HttpResponse<Void> r = http.send(HttpRequest.newBuilder(URI.create(d.url())).timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("Lanefield-Signature", Signature.sign(d.secret(), t, body))
                    .header("Lanefield-Event-Id", d.eventId())
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.discarding());
            status = r.statusCode();
        } catch (Exception e) {
            error = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        int attempt = d.attempts() + 1;
        if (status >= 200 && status < 300) {
            db.sql("UPDATE webhook_deliveries SET status = 'delivered', attempts = ?, last_status = ?, delivered_at = now() WHERE id = ?").params(attempt, status, d.id()).update();
            metrics.counter("webhook_deliveries", "outcome", "delivered").increment();
        } else {
            boolean dead = attempt >= MAX_ATTEMPTS;
            db.sql("UPDATE webhook_deliveries SET status = ?, attempts = ?, last_status = ?, last_error = ?, next_attempt_at = now() + make_interval(secs => ?) WHERE id = ?")
                    .params(dead ? "failed" : "pending", attempt, status, error, (double) backoffSeconds(attempt), d.id())
                    .update();
            metrics.counter("webhook_deliveries", "outcome", dead ? "failed" : "retry").increment();
            if (dead) log.warn("webhook delivery {} failed after {} attempts", d.id(), attempt);
        }
    }
}
