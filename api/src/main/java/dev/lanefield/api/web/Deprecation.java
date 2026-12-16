package dev.lanefield.api.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** /v1 is deprecated: RFC 9745 Deprecation, RFC 8594 Sunset, and a link to the migration guide. */
@Component
public class Deprecation extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        if (req.getRequestURI().startsWith("/v1/")) {
            res.setHeader("Deprecation", "@1798761600"); // 2027-01-01
            res.setHeader("Sunset", "Thu, 01 Jul 2027 00:00:00 GMT");
            res.setHeader("Link", "<https://developers.lanefield.example/migrate-v2>; rel=\"deprecation\"");
        }
        chain.doFilter(req, res);
    }
}
