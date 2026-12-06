package com.bhagwan.ems.gateway.filter;

import java.net.InetSocketAddress;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.bhagwan.ems.gateway.security.JsonErrors;

import reactor.core.publisher.Mono;

/**
 * Limits login attempts per client IP (default: 5 per minute) to slow down
 * password-guessing attacks. The 6th attempt in the window gets HTTP 429.
 *
 * Kept in memory to stay simple. With several gateway instances the counters
 * must be shared, which is what Spring Cloud Gateway's RequestRateLimiter
 * with Redis does in production.
 */
@Component
public class LoginRateLimitFilter implements GlobalFilter, Ordered {

    static final String LOGIN_PATH = "/api/v1/auth/login";

    private static final Logger log = LoggerFactory.getLogger(LoginRateLimitFilter.class);

    private final int maxAttempts;
    private final Duration window;
    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Autowired
    public LoginRateLimitFilter(@Value("${ems.gateway.login-rate-limit.max-attempts:5}") int maxAttempts,
                                @Value("${ems.gateway.login-rate-limit.window:1m}") Duration window) {
        this(maxAttempts, window, Clock.systemUTC());
    }

    LoginRateLimitFilter(int maxAttempts, Duration window, Clock clock) {
        this.maxAttempts = maxAttempts;
        this.window = window;
        this.clock = clock;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!isLoginRequest(exchange)) {
            return chain.filter(exchange);
        }
        String clientIp = clientIp(exchange);
        long now = clock.millis();

        // Fixed window: one counter per IP, reset when the window has passed.
        Window current = windows.compute(clientIp, (ip, w) ->
                (w == null || now - w.startMillis >= window.toMillis()) ? new Window(now, 1) : w.increment());

        if (current.count > maxAttempts) {
            long retryAfter = Math.max(1, (current.startMillis + window.toMillis() - now) / 1000);
            log.warn("Login rate limit hit for {} ({} attempts)", clientIp, current.count);
            exchange.getResponse().getHeaders().set("Retry-After", String.valueOf(retryAfter));
            return JsonErrors.write(exchange, HttpStatus.TOO_MANY_REQUESTS,
                    "Too many login attempts. Try again in " + retryAfter + " seconds.");
        }
        cleanUpOccasionally(now);
        return chain.filter(exchange);
    }

    private boolean isLoginRequest(ServerWebExchange exchange) {
        return HttpMethod.POST.equals(exchange.getRequest().getMethod())
                && LOGIN_PATH.equals(exchange.getRequest().getURI().getPath());
    }

    private static String clientIp(ServerWebExchange exchange) {
        InetSocketAddress address = exchange.getRequest().getRemoteAddress();
        return address != null && address.getAddress() != null ? address.getAddress().getHostAddress() : "unknown";
    }

    /** Drop expired windows so the map does not grow forever. */
    private void cleanUpOccasionally(long now) {
        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(e -> now - e.getValue().startMillis >= window.toMillis());
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }

    private record Window(long startMillis, int count) {
        Window increment() {
            return new Window(startMillis, count + 1);
        }
    }
}
