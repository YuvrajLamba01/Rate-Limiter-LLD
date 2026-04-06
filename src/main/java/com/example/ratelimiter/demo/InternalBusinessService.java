package com.example.ratelimiter.demo;

import com.example.ratelimiter.api.RateLimiter;
import com.example.ratelimiter.core.RateLimitDecision;

import java.util.Objects;

public final class InternalBusinessService {
    private final RateLimiter rateLimiter;
    private final ExternalProviderClient providerClient;

    public InternalBusinessService(RateLimiter rateLimiter, ExternalProviderClient providerClient) {
        this.rateLimiter = Objects.requireNonNull(rateLimiter, "rateLimiter");
        this.providerClient = Objects.requireNonNull(providerClient, "providerClient");
    }

    public String handleClientRequest(String tenantId, String requestId, boolean needsExternalCall) {
        String businessResult = "local-business-result-" + requestId;

        if (!needsExternalCall) {
            return businessResult + "-without-external-call";
        }

        RateLimitDecision decision = rateLimiter.allow(tenantId);
        if (!decision.isAllowed()) {
            return "graceful-fallback-rate-limited-" + decision.violatedRuleIds();
        }

        String providerResult = providerClient.invokePaidResource(requestId);
        return businessResult + "-with-" + providerResult;
    }
}
