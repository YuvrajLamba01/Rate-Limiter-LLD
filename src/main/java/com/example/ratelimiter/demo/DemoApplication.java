package com.example.ratelimiter.demo;

import com.example.ratelimiter.algorithm.FixedWindowCounterAlgorithm;
import com.example.ratelimiter.algorithm.SlidingWindowCounterAlgorithm;
import com.example.ratelimiter.core.PluggableRateLimiter;
import com.example.ratelimiter.core.RateLimitRule;
import com.example.ratelimiter.core.TimeProvider;
import com.example.ratelimiter.policy.InMemoryRateLimitPolicyProvider;

import java.time.Duration;
import java.util.List;

public final class DemoApplication {
    public static void main(String[] args) {
        List<RateLimitRule> defaultRules = List.of(
                new RateLimitRule("minute-limit", 100, Duration.ofMinutes(1)),
                new RateLimitRule("hour-limit", 1000, Duration.ofHours(1))
        );

        InMemoryRateLimitPolicyProvider policyProvider = new InMemoryRateLimitPolicyProvider(defaultRules);
        policyProvider.putRules("T1", List.of(new RateLimitRule("t1-minute", 5, Duration.ofMinutes(1))));

        PluggableRateLimiter limiter = new PluggableRateLimiter(
                policyProvider,
                TimeProvider.system(),
                new FixedWindowCounterAlgorithm()
        );

        InternalBusinessService service = new InternalBusinessService(limiter, new ExternalProviderClient());

        System.out.println("Using: fixed window");
        runTenantScenario(service, "T1");

        limiter.switchAlgorithm(new SlidingWindowCounterAlgorithm());

        System.out.println("Using: sliding window");
        runTenantScenario(service, "T1");
    }

    private static void runTenantScenario(InternalBusinessService service, String tenantId) {
        for (int i = 1; i <= 7; i++) {
            boolean needsExternalCall = true;
            String response = service.handleClientRequest(tenantId, "req-" + i, needsExternalCall);
            System.out.println("Request " + i + " -> " + response);
        }

        String noExternalCallResponse = service.handleClientRequest(tenantId, "req-no-external", false);
        System.out.println("No external call path -> " + noExternalCallResponse);
        System.out.println();
    }
}
