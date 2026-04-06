package com.example.ratelimiter.core;

import com.example.ratelimiter.api.RateLimiter;
import com.example.ratelimiter.api.RateLimitingAlgorithm;
import com.example.ratelimiter.policy.RateLimitPolicyProvider;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class PluggableRateLimiter implements RateLimiter {
    private final RateLimitPolicyProvider policyProvider;
    private final TimeProvider timeProvider;
    private final AtomicReference<RateLimitingAlgorithm> algorithmRef;

    public PluggableRateLimiter(RateLimitPolicyProvider policyProvider,
                                TimeProvider timeProvider,
                                RateLimitingAlgorithm initialAlgorithm) {
        this.policyProvider = Objects.requireNonNull(policyProvider, "policyProvider");
        this.timeProvider = Objects.requireNonNull(timeProvider, "timeProvider");
        this.algorithmRef = new AtomicReference<>(Objects.requireNonNull(initialAlgorithm, "initialAlgorithm"));
    }

    public void switchAlgorithm(RateLimitingAlgorithm newAlgorithm) {
        algorithmRef.set(Objects.requireNonNull(newAlgorithm, "newAlgorithm"));
    }

    @Override
    public RateLimitDecision allow(String key) {
        List<RateLimitRule> rules = policyProvider.rulesFor(key);
        return algorithmRef.get().allow(key, rules, timeProvider.currentTimeMillis());
    }
}
