package com.bhagwan.ems.gateway.filter;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Runs for EVERY request that passes through the gateway.
 *
 * 1. Makes sure the request has an X-Correlation-Id (creates one if the
 *    client did not send it) and forwards it to the downstream service,
 *    so one request can be followed across services in the logs.
 * 2. Logs method, path, response status and time taken.
 */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();

        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        final String id = correlationId;

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(CORRELATION_ID_HEADER, id)
                .build();
        exchange.getResponse().getHeaders().set(CORRELATION_ID_HEADER, id);

        log.info("--> {} {} [correlationId={}]", request.getMethod(), request.getURI().getPath(), id);

        return chain.filter(exchange.mutate().request(request).build())
                .doFinally(signal -> log.info("<-- {} {} status={} time={}ms [correlationId={}]",
                        request.getMethod(),
                        request.getURI().getPath(),
                        exchange.getResponse().getStatusCode(),
                        System.currentTimeMillis() - start,
                        id));
    }

    /** Run before all other filters so every log line has the correlation id. */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
