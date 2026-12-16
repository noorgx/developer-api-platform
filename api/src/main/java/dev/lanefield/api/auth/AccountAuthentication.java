package dev.lanefield.api.auth;

import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class AccountAuthentication extends AbstractAuthenticationToken {
    private final Account account;
    private final String method;

    public AccountAuthentication(Account account, String method) {
        super(List.of(new SimpleGrantedAuthority("SCOPE_shipments")));
        this.account = account;
        this.method = method;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public Account getPrincipal() {
        return account;
    }

    public String method() {
        return method;
    }
}
