package com.example.ratelimiter.api;

import com.example.ratelimiter.core.RateLimitDecision;

public interface RateLimiter {
    RateLimitDecision allow(String key);
}
