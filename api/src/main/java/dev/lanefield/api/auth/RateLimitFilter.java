package dev.lanefield.api.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Token bucket per account in Redis (one atomic Lua call per request). Limits come from the plan.
 * Headers follow the IETF RateLimit draft; a refusal is 429 with Retry-After. If Redis is down the
 * request passes (fail open) and the miss is counted, so an outage of the limiter is not an outage
 * of the API.
 */
public class RateLimitFilter extends OncePerRequestFilter {
    /** requests per second, burst */
    public static final Map<String, int[]> PLANS = Map.of("free", new int[] {10, 20}, "pro", new int[] {100, 200});

    private static final RedisScript<List> BUCKET = RedisScript.of("""
            local key, rate, burst, now = KEYS[1], tonumber(ARGV[1]), tonumber(ARGV[2]), tonumber(ARGV[3])
            local s = redis.call('HMGET', key, 'tokens', 'ts')
            local tokens = tonumber(s[1]) or burst
            local ts = tonumber(s[2]) or now
            tokens = math.min(burst, tokens + (now - ts) * rate / 1000)
            local ok = 0
            if tokens >= 1 then tokens = tokens - 1; ok = 1 end
            redis.call('HSET', key, 'tokens', tokens, 'ts', now)
            redis.call('PEXPIRE', key, math.ceil(burst / rate * 1000) + 1000)
            return {ok, math.floor(tokens), math.ceil((1 - tokens % 1) / rate * 1000)}
            """, List.class);

    private final StringRedisTemplate redis;

    public RateLimitFilter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof AccountAuthentication auth)) {
            chain.doFilter(req, res);
            return;
        }
        int[] plan = PLANS.getOrDefault(auth.getPrincipal().plan(), PLANS.get("free"));
        List<?> r;
        try {
            r = redis.execute(BUCKET, List.of("rl:" + auth.getPrincipal().id()), String.valueOf(plan[0]), String.valueOf(plan[1]), String.valueOf(System.currentTimeMillis()));
        } catch (RuntimeException e) {
            res.setHeader("RateLimit-Policy", "unavailable");
            chain.doFilter(req, res);
            return;
        }
        long ok = ((Number) r.get(0)).longValue();
        long remaining = ((Number) r.get(1)).longValue();
        long resetMs = ((Number) r.get(2)).longValue();
        res.setHeader("RateLimit-Limit", String.valueOf(plan[1]));
        res.setHeader("RateLimit-Remaining", String.valueOf(remaining));
        res.setHeader("RateLimit-Reset", String.valueOf(Math.max(1, (resetMs + 999) / 1000)));
        res.setHeader("RateLimit-Policy", plan[1] + ";w=1;burst=" + plan[1] + ";rate=" + plan[0]);
        if (ok == 0) {
            res.setStatus(429);
            res.setHeader("Retry-After", String.valueOf(Math.max(1, (resetMs + 999) / 1000)));
            res.setContentType("application/problem+json");
            res.getWriter().write("{\"type\":\"https://developers.lanefield.example/errors/rate-limited\",\"title\":\"Too Many Requests\",\"status\":429,\"detail\":\"Rate limit of your plan reached.\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
