package dev.lanefield.api.webhooks;

import java.net.InetAddress;
import java.net.URI;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Where webhooks may be sent. Production: https only, and the host must resolve to public
 * addresses (no loopback, private, link-local or metadata ranges), checked when the endpoint is
 * created and again before every send, so a DNS change cannot point it inside the network.
 * Local runs set webhooks.allowed-hosts to the test receiver, which also keeps test traffic
 * (and fuzzed URLs) from ever leaving the machine.
 */
@Component
public class UrlPolicy {
    private final Set<String> allowed;

    public UrlPolicy(@Value("${webhooks.allowed-hosts:}") String allowedHosts) {
        this.allowed = Arrays.stream(allowedHosts.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }

    /** Null when the URL is acceptable, otherwise the reason. */
    public String problem(String url) {
        URI u;
        try {
            u = URI.create(url);
        } catch (IllegalArgumentException e) {
            return "not a valid URL";
        }
        String host = u.getHost();
        if (host == null) return "the URL has no host";
        if (!allowed.isEmpty()) return allowed.contains(host) ? null : "host is not on this environment's allow list";
        if (!"https".equals(u.getScheme())) return "webhook URLs must use https";
        try {
            for (InetAddress a : InetAddress.getAllByName(host)) {
                if (a.isLoopbackAddress() || a.isSiteLocalAddress() || a.isLinkLocalAddress() || a.isAnyLocalAddress() || a.isMulticastAddress()
                        || isUniqueLocal(a)) {
                    return "host resolves to a private address";
                }
            }
        } catch (Exception e) {
            return "host does not resolve";
        }
        return null;
    }

    private static boolean isUniqueLocal(InetAddress a) {
        byte[] b = a.getAddress();
        return b.length == 16 && (b[0] & 0xFE) == 0xFC; // fc00::/7
    }
}
