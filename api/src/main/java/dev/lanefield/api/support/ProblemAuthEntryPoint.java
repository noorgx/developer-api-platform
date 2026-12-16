package dev.lanefield.api.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

/** 401 as problem+json, with the challenge header for both schemes. */
public class ProblemAuthEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException e) throws IOException {
        res.setStatus(401);
        res.setHeader("WWW-Authenticate", "Bearer, ApiKey header=\"X-API-Key\"");
        res.setContentType("application/problem+json");
        res.getWriter().write("{\"type\":\"https://developers.lanefield.example/errors/unauthenticated\",\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Send an API key in X-API-Key or an OAuth2 bearer token.\"}");
    }
}
