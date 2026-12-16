package dev.lanefield.api.shipments;

import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Local and demo only: plays the carrier, moving open shipments one step every few seconds. */
@Component
@ConditionalOnProperty(name = "simulator.enabled", havingValue = "true")
public class Simulator {
    private final JdbcClient db;
    private final Shipments shipments;

    public Simulator(JdbcClient db, Shipments shipments) {
        this.db = db;
        this.shipments = shipments;
    }

    @Scheduled(fixedDelayString = "${simulator.step-ms:3000}")
    public void step() {
        List<String> ids = db.sql("""
                SELECT id FROM shipments WHERE status NOT IN ('delivered', 'cancelled') AND updated_at < now() - interval '2 seconds'
                ORDER BY updated_at LIMIT 200""").query(String.class).list();
        ids.forEach(shipments::advance);
    }
}
