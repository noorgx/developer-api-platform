package dev.lanefield.api.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** X-API-Key authentication. A request with a bearer token goes on to the JWT resource server. */
public class ApiKeyFilter extends OncePerRequestFilter {
    private final Accounts accounts;

    public ApiKeyFilter(Accounts accounts) {
        this.accounts = accounts;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String key = req.getHeader("X-API-Key");
        if (key != null) {
            var account = accounts.byApiKey(key);
            if (account.isEmpty()) {
                res.setStatus(401);
                res.setContentType("application/problem+json");
                res.getWriter().write("{\"type\":\"https://developers.lanefield.example/errors/unauthorized\",\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Unknown or revoked API key.\"}");
                return;
            }
            SecurityContextHolder.getContext().setAuthentication(new AccountAuthentication(account.get(), "api_key"));
        }
        chain.doFilter(req, res);
    }
}
