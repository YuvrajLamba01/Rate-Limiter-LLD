package com.example.ratelimiter.policy;

import com.example.ratelimiter.core.RateLimitRule;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryRateLimitPolicyProvider implements RateLimitPolicyProvider {
    private final Map<String, List<RateLimitRule>> keyToRules = new ConcurrentHashMap<>();
    private final List<RateLimitRule> defaultRules;

    public InMemoryRateLimitPolicyProvider(List<RateLimitRule> defaultRules) {
        this.defaultRules = List.copyOf(Objects.requireNonNull(defaultRules, "defaultRules"));
    }

    public void putRules(String key, List<RateLimitRule> rules) {
        keyToRules.put(Objects.requireNonNull(key, "key"), List.copyOf(Objects.requireNonNull(rules, "rules")));
    }

    @Override
    public List<RateLimitRule> rulesFor(String key) {
        List<RateLimitRule> rules = keyToRules.get(key);
        if (rules == null) {
            return defaultRules;
        }
        return rules;
    }
}
