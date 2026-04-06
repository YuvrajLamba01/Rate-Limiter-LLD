package com.example.ratelimiter.demo;

public final class ExternalProviderClient {
    public String invokePaidResource(String payload) {
        return "provider-response-for-" + payload;
    }
}
