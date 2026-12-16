package dev.lanefield.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.lanefield.api.shipments.Shipments;
import dev.lanefield.api.webhooks.Signature;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UnitTest {

    @Test
    void a_signature_verifies_and_a_changed_body_or_old_timestamp_does_not() {
        long now = 1_800_000_000L;
        String header = Signature.sign("whsec_x", now, "{\"a\":1}");
        assertTrue(Signature.verify("whsec_x", header, "{\"a\":1}", now));
        assertFalse(Signature.verify("whsec_x", header, "{\"a\":2}", now), "body changed");
        assertFalse(Signature.verify("whsec_y", header, "{\"a\":1}", now), "other secret");
        assertFalse(Signature.verify("whsec_x", header, "{\"a\":1}", now + 301), "replayed after 5 minutes");
    }

    @Test
    void v1_folds_statuses_and_reports_grams() {
        var r = new Shipments.Row("shp_1", "acct", "ORD-1", "out_for_delivery", Map.of(), Map.of(), 2500, "kg", "LF1GB", OffsetDateTime.now(), OffsetDateTime.now());
        Map<String, Object> v1 = Shipments.v1(r);
        assertEquals("in_transit", v1.get("status"));
        assertEquals(2500, v1.get("weight_grams"));
        assertEquals(Map.of("value", 2.5, "unit", "kg"), Shipments.v2(r).get("weight"));
    }

    @Test
    void retry_backoff_doubles_and_caps_at_an_hour() {
        assertEquals(10, dev.lanefield.api.webhooks.DispatcherAccess.backoff(1));
        assertEquals(20, dev.lanefield.api.webhooks.DispatcherAccess.backoff(2));
        assertEquals(3600, dev.lanefield.api.webhooks.DispatcherAccess.backoff(12));
    }
}
