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

public final class SlidingWindowCounterAlgorithm implements RateLimitingAlgorithm {
    private static final class SlidingCounterState {
        long currentWindowStart;
        int currentCount;
        int previousCount;
    }

    private final Map<String, Map<String, SlidingCounterState>> keyToRuleState = new ConcurrentHashMap<>();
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
            Map<String, SlidingCounterState> perRule = keyToRuleState.computeIfAbsent(key, ignored -> new HashMap<>());
            List<String> violations = new ArrayList<>();

            for (RateLimitRule rule : rules) {
                SlidingCounterState state = perRule.computeIfAbsent(rule.id(), ignored -> new SlidingCounterState());
                long windowMs = rule.window().toMillis();
                long alignedStart = (nowEpochMillis / windowMs) * windowMs;

                rollWindowIfNeeded(state, alignedStart, windowMs);
                double estimatedCount = estimateSlidingCount(state, nowEpochMillis, windowMs);

                if (estimatedCount >= rule.maxRequests()) {
                    violations.add(rule.id());
                }
            }

            if (!violations.isEmpty()) {
                return RateLimitDecision.denied(name(), key, violations);
            }

            for (RateLimitRule rule : rules) {
                SlidingCounterState state = perRule.get(rule.id());
                state.currentCount++;
            }

            return RateLimitDecision.allowed(name(), key);
        } finally {
            lock.unlock();
        }
    }

    private void rollWindowIfNeeded(SlidingCounterState state, long alignedStart, long windowMs) {
        if (state.currentWindowStart == 0L) {
            state.currentWindowStart = alignedStart;
            state.currentCount = 0;
            state.previousCount = 0;
            return;
        }

        if (alignedStart == state.currentWindowStart) {
            return;
        }

        if (alignedStart == state.currentWindowStart + windowMs) {
            state.previousCount = state.currentCount;
            state.currentCount = 0;
            state.currentWindowStart = alignedStart;
            return;
        }

        state.previousCount = 0;
        state.currentCount = 0;
        state.currentWindowStart = alignedStart;
    }

    private double estimateSlidingCount(SlidingCounterState state, long nowEpochMillis, long windowMs) {
        long elapsedInCurrentWindow = nowEpochMillis - state.currentWindowStart;
        double previousWeight = (double) (windowMs - elapsedInCurrentWindow) / windowMs;
        if (previousWeight < 0.0) {
            previousWeight = 0.0;
        }
        return state.currentCount + (state.previousCount * previousWeight);
    }

    @Override
    public String name() {
        return "sliding-window-counter";
    }
}
