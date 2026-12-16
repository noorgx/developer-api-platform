package dev.lanefield.api.webhooks;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class UrlPolicyTest {
    @Test
    void production_rules_refuse_http_and_private_addresses() {
        UrlPolicy p = new UrlPolicy("");
        assertNotNull(p.problem("http://example.com/hook"), "plain http");
        assertNotNull(p.problem("https://127.0.0.1/hook"), "loopback");
        assertNotNull(p.problem("https://10.0.0.5/hook"), "private range");
        assertNotNull(p.problem("https://169.254.169.254/latest/meta-data"), "cloud metadata");
        assertNotNull(p.problem("https://[::1]/hook"), "IPv6 loopback");
    }

    @Test
    void an_allow_list_admits_only_its_hosts() {
        UrlPolicy p = new UrlPolicy("webhook-sink");
        assertNull(p.problem("http://webhook-sink:8099/hook"));
        assertNotNull(p.problem("https://10q.dev/hook"));
    }
}
