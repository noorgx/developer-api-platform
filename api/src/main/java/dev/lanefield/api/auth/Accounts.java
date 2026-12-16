package dev.lanefield.api.auth;

import dev.lanefield.api.support.Ids;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Accounts and their credentials: hashed API keys and one OAuth2 client each. */
@Service
public class Accounts {
    private final JdbcClient db;
    private final RegisteredClientRepository clients;
    private final PasswordEncoder encoder;

    public Accounts(JdbcClient db, RegisteredClientRepository clients, PasswordEncoder encoder) {
        this.db = db;
        this.clients = clients;
        this.encoder = encoder;
    }

    public record Created(String accountId, String apiKey, String clientId, String clientSecret) {}

    static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Creates an account with an API key and an OAuth2 client; secrets are returned once, never stored in clear. */
    @Transactional
    public Created create(String name, String plan) {
        String id = Ids.of("acct");
        db.sql("INSERT INTO accounts (id, name, plan) VALUES (?, ?, ?)").params(id, name, plan).update();
        String key = "lf_test_" + Ids.random(32);
        db.sql("INSERT INTO api_keys (id, account_id, prefix, key_hash) VALUES (?, ?, ?, ?)")
                .params(Ids.of("key"), id, key.substring(0, 16), sha256(key))
                .update();
        String clientId = "client_" + Ids.random(16);
        String secret = "cs_" + Ids.random(40);
        clients.save(RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(clientId)
                .clientName(name)
                .clientSecret(encoder.encode(secret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("shipments")
                .tokenSettings(TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(30)).build())
                .build());
        db.sql("INSERT INTO account_clients (client_id, account_id) VALUES (?, ?)").params(clientId, id).update();
        return new Created(id, key, clientId, secret);
    }

    private record KeyRow(String id, String plan, String hash) {}

    /** Finds the key by its prefix, then compares the full hash in constant time. */
    public Optional<Account> byApiKey(String key) {
        if (key == null || key.length() < 20) return Optional.empty();
        String want = sha256(key);
        return db.sql("""
                        SELECT a.id, a.plan, k.key_hash FROM api_keys k JOIN accounts a ON a.id = k.account_id
                        WHERE k.prefix = ? AND k.revoked_at IS NULL""")
                .param(key.substring(0, 16))
                .query((rs, n) -> new KeyRow(rs.getString("id"), rs.getString("plan"), rs.getString("key_hash")))
                .optional()
                .filter(r -> MessageDigest.isEqual(r.hash().getBytes(StandardCharsets.UTF_8), want.getBytes(StandardCharsets.UTF_8)))
                .map(r -> new Account(r.id(), r.plan()));
    }

    public Optional<Account> byClientId(String clientId) {
        return db.sql("SELECT a.id, a.plan FROM account_clients c JOIN accounts a ON a.id = c.account_id WHERE c.client_id = ?")
                .param(clientId)
                .query((rs, n) -> new Account(rs.getString("id"), rs.getString("plan")))
                .optional();
    }
}
