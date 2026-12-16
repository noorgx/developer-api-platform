package dev.lanefield.api.web;

import dev.lanefield.api.auth.Accounts;
import dev.lanefield.api.support.Problems;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Creates accounts with credentials. Behind ADMIN_TOKEN; not routed by Kong (internal only). */
@RestController
public class AdminController {
    private final Accounts accounts;
    private final String token;

    public AdminController(Accounts accounts, @Value("${admin.token}") String token) {
        this.accounts = accounts;
        this.token = token;
    }

    public record NewAccount(String name, String plan) {}

    @PostMapping("/admin/accounts")
    Accounts.Created create(@RequestHeader("X-Admin-Token") String given, @RequestBody NewAccount body) {
        if (!java.security.MessageDigest.isEqual(token.getBytes(), given.getBytes())) {
            throw new Problems.ApiException(HttpStatus.FORBIDDEN, "forbidden", "Admin token required.");
        }
        return accounts.create(body.name(), body.plan() == null ? "free" : body.plan());
    }

}
