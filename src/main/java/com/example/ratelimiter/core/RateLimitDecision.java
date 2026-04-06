package com.example.ratelimiter.core;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class RateLimitDecision {
    private final boolean allowed;
    private final String algorithm;
    private final String key;
    private final List<String> violatedRuleIds;

    private RateLimitDecision(boolean allowed, String algorithm, String key, List<String> violatedRuleIds) {
        this.allowed = allowed;
        this.algorithm = Objects.requireNonNull(algorithm, "algorithm");
        this.key = Objects.requireNonNull(key, "key");
        this.violatedRuleIds = List.copyOf(violatedRuleIds);
    }

    public static RateLimitDecision allowed(String algorithm, String key) {
        return new RateLimitDecision(true, algorithm, key, Collections.emptyList());
    }

    public static RateLimitDecision denied(String algorithm, String key, List<String> violatedRuleIds) {
        if (violatedRuleIds == null || violatedRuleIds.isEmpty()) {
            throw new IllegalArgumentException("violatedRuleIds must not be empty for denied decision");
        }
        return new RateLimitDecision(false, algorithm, key, violatedRuleIds);
    }

    public boolean isAllowed() {
        return allowed;
    }

    public String algorithm() {
        return algorithm;
    }

    public String key() {
        return key;
    }

    public List<String> violatedRuleIds() {
        return violatedRuleIds;
    }

    @Override
    public String toString() {
        return "RateLimitDecision{" +
                "allowed=" + allowed +
                ", algorithm='" + algorithm + '\'' +
                ", key='" + key + '\'' +
                ", violatedRuleIds=" + violatedRuleIds +
                '}';
    }
}
