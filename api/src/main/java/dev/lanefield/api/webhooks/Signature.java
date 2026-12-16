package dev.lanefield.api.webhooks;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Lanefield-Signature: "t=<unix>,v1=<hex HMAC-SHA256(secret, t + "." + body)>". Receivers reject a t older than 5 minutes. */
public final class Signature {
    private Signature() {}

    public static String sign(String secret, long t, String body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return "t=" + t + ",v1=" + HexFormat.of().formatHex(mac.doFinal((t + "." + body).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean verify(String secret, String header, String body, long nowSeconds) {
        String t = null, v1 = null;
        for (String part : header.split(",")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].equals("t")) t = kv[1];
            if (kv.length == 2 && kv[0].equals("v1")) v1 = kv[1];
        }
        if (t == null || v1 == null) return false;
        long ts = Long.parseLong(t);
        if (Math.abs(nowSeconds - ts) > 300) return false;
        return MessageDigest.isEqual(sign(secret, ts, body).getBytes(StandardCharsets.UTF_8), ("t=" + t + ",v1=" + v1).getBytes(StandardCharsets.UTF_8));
    }
}
