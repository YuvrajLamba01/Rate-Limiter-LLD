package com.example.ratelimiter.api;

import com.example.ratelimiter.core.RateLimitDecision;
import com.example.ratelimiter.core.RateLimitRule;

import java.util.List;

public interface RateLimitingAlgorithm {
    RateLimitDecision allow(String key, List<RateLimitRule> rules, long nowEpochMillis);

    String name();
}
