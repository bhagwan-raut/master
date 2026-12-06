package com.bhagwan.ems.gateway.filter;

import java.util.List;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Tells the downstream service WHO is calling.
 *
 * 1. Always deletes any X-User-* headers sent by the client (anti-spoofing:
 *    otherwise anyone could send "X-User-Role: ADMIN").
 * 2. If the request had a valid JWT, copies its claims into trusted headers.
 *
 * Services then only read headers; they never need the JWT secret.
 */
@Component
public class UserHeadersFilter implements GlobalFilter, Ordered {

    // Same names as com.bhagwan.ems.common.security.GatewayHeaders in the services.
    public static final String USER_ID = "X-User-Id";
    public static final String USERNAME = "X-Username";
    public static final String ROLE = "X-User-Role";
    public static final String EMPLOYEE_ID = "X-Employee-Id";

    private static final List<String> USER_HEADERS = List.of(USER_ID, USERNAME, ROLE, EMPLOYEE_ID);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest cleaned = exchange.getRequest().mutate()
                .headers(headers -> USER_HEADERS.forEach(headers::remove))
                .build();
        ServerWebExchange cleanedExchange = exchange.mutate().request(cleaned).build();

        return exchange.getPrincipal()
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(principal -> withUserHeaders(cleanedExchange, ((JwtAuthenticationToken) principal).getToken()))
                .defaultIfEmpty(cleanedExchange)
                .flatMap(chain::filter);
    }

    private ServerWebExchange withUserHeaders(ServerWebExchange exchange, Jwt jwt) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.set(USERNAME, jwt.getSubject());
                    setIfPresent(headers, USER_ID, jwt.getClaims().get("uid"));
                    setIfPresent(headers, ROLE, jwt.getClaims().get("role"));
                    setIfPresent(headers, EMPLOYEE_ID, jwt.getClaims().get("employeeId"));
                })
                .build();
        return exchange.mutate().request(request).build();
    }

    private static void setIfPresent(org.springframework.http.HttpHeaders headers, String name, Object value) {
        if (value != null) {
            headers.set(name, String.valueOf(value));
        }
    }

    /** Early, before routing; after RequestLoggingFilter. */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
