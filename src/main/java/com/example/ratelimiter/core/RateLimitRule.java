package com.example.ratelimiter.core;

import java.time.Duration;
import java.util.Objects;

public final class RateLimitRule {
    private final String id;
    private final int maxRequests;
    private final Duration window;

    public RateLimitRule(String id, int maxRequests, Duration window) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("rule id must not be blank");
        }
        if (maxRequests <= 0) {
            throw new IllegalArgumentException("maxRequests must be > 0");
        }
        if (window == null || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("window must be positive");
        }
        this.id = id;
        this.maxRequests = maxRequests;
        this.window = window;
    }

    public String id() {
        return id;
    }

    public int maxRequests() {
        return maxRequests;
    }

    public Duration window() {
        return window;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RateLimitRule that)) {
            return false;
        }
        return maxRequests == that.maxRequests && Objects.equals(id, that.id) && Objects.equals(window, that.window);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, maxRequests, window);
    }

    @Override
    public String toString() {
        return "RateLimitRule{" +
                "id='" + id + '\'' +
                ", maxRequests=" + maxRequests +
                ", window=" + window +
                '}';
    }
}
