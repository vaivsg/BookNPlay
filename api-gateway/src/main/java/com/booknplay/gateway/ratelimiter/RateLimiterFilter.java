package com.booknplay.gateway.ratelimiter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiterFilter implements GlobalFilter, Ordered {

    private final Map<String, RateLimitState> cache = new ConcurrentHashMap<>();
    private final int capacity;
    private final int refillTokens;
    private final Duration refillPeriod;

    public RateLimiterFilter(@Value("${booknplay.gateway.rate-limiter.capacity:200}") int capacity,
                             @Value("${booknplay.gateway.rate-limiter.refill-tokens:200}") int refillTokens,
                             @Value("${booknplay.gateway.rate-limiter.refill-period:PT1M}") Duration refillPeriod) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriod = refillPeriod;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!exchange.getRequest().getPath().value().startsWith("/api/v1/bookings")) {
            return chain.filter(exchange);
        }

        String key = resolveKey(exchange);
        RateLimitState state = cache.computeIfAbsent(key, this::newState);
        if (tryConsume(state)) {
            return chain.filter(exchange);
        }
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        return exchange.getResponse().setComplete();
    }

    private String resolveKey(ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        String method = exchange.getRequest().getMethod().name();
        String client = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (client == null) {
            client = exchange.getRequest().getRemoteAddress() != null ?
                    exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";
        }
        return client + ":" + method + ":" + path;
    }

    private RateLimitState newState(String key) {
        return new RateLimitState(capacity, refillPeriod);
    }

    private boolean tryConsume(RateLimitState state) {
        synchronized (state) {
            long now = Instant.now().toEpochMilli();
            if (now - state.windowStart >= state.refillPeriod.toMillis()) {
                state.windowStart = now;
                state.tokens = Math.min(capacity, state.tokens + refillTokens);
            }
            if (state.tokens > 0) {
                state.tokens -= 1;
                return true;
            }
            return false;
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private static final class RateLimitState {
        private final Duration refillPeriod;
        private volatile int tokens;
        private volatile long windowStart;

        private RateLimitState(int capacity, Duration refillPeriod) {
            this.tokens = capacity;
            this.refillPeriod = refillPeriod;
            this.windowStart = Instant.now().toEpochMilli();
        }
    }
}

