package com.example.ratelimiter.algorithm;

import com.example.ratelimiter.api.RateLimitingAlgorithm;
import com.example.ratelimiter.core.RateLimitDecision;
import com.example.ratelimiter.core.RateLimitRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public final class FixedWindowCounterAlgorithm implements RateLimitingAlgorithm {
    private static final class WindowState {
        long windowStart;
        int count;
    }

    private final Map<String, Map<String, WindowState>> keyToRuleState = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> keyLocks = new ConcurrentHashMap<>();

    @Override
    public RateLimitDecision allow(String key, List<RateLimitRule> rules, long nowEpochMillis) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(rules, "rules");

        if (rules.isEmpty()) {
            return RateLimitDecision.allowed(name(), key);
        }

        ReentrantLock lock = keyLocks.computeIfAbsent(key, ignored -> new ReentrantLock());
        lock.lock();
        try {
            Map<String, WindowState> perRule = keyToRuleState.computeIfAbsent(key, ignored -> new HashMap<>());
            List<String> violations = new ArrayList<>();

            for (RateLimitRule rule : rules) {
                long windowMs = rule.window().toMillis();
                long alignedStart = (nowEpochMillis / windowMs) * windowMs;
                WindowState state = perRule.computeIfAbsent(rule.id(), ignored -> new WindowState());

                if (state.windowStart != alignedStart) {
                    state.windowStart = alignedStart;
                    state.count = 0;
                }

                if (state.count >= rule.maxRequests()) {
                    violations.add(rule.id());
                }
            }

            if (!violations.isEmpty()) {
                return RateLimitDecision.denied(name(), key, violations);
            }

            for (RateLimitRule rule : rules) {
                WindowState state = perRule.get(rule.id());
                state.count++;
            }

            return RateLimitDecision.allowed(name(), key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public String name() {
        return "fixed-window-counter";
    }
}
