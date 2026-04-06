package com.example.ratelimiter.policy;

import com.example.ratelimiter.core.RateLimitRule;

import java.util.List;

public interface RateLimitPolicyProvider {
    List<RateLimitRule> rulesFor(String key);
}
