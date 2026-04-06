# Class Diagram

```mermaid
classDiagram
    class RateLimiter {
      <<interface>>
      +allow(key) RateLimitDecision
    }

    class RateLimitingAlgorithm {
      <<interface>>
      +allow(key, rules, nowEpochMillis) RateLimitDecision
      +name() String
    }

    class PluggableRateLimiter {
      -RateLimitPolicyProvider policyProvider
      -TimeProvider timeProvider
      -AtomicReference~RateLimitingAlgorithm~ algorithmRef
      +switchAlgorithm(newAlgorithm)
      +allow(key) RateLimitDecision
    }

    class RateLimitPolicyProvider {
      <<interface>>
      +rulesFor(key) List~RateLimitRule~
    }

    class InMemoryRateLimitPolicyProvider {
      -Map~String, List~RateLimitRule~~ keyToRules
      -List~RateLimitRule~ defaultRules
      +putRules(key, rules)
      +rulesFor(key) List~RateLimitRule~
    }

    class RateLimitRule {
      +id() String
      +maxRequests() int
      +window() Duration
    }

    class RateLimitDecision {
      +isAllowed() boolean
      +algorithm() String
      +key() String
      +violatedRuleIds() List~String~
    }

    class FixedWindowCounterAlgorithm
    class SlidingWindowCounterAlgorithm

    class TimeProvider {
      <<interface>>
      +currentTimeMillis() long
    }

    class InternalBusinessService {
      -RateLimiter rateLimiter
      -ExternalProviderClient providerClient
      +handleClientRequest(tenantId, requestId, needsExternalCall) String
    }

    class ExternalProviderClient {
      +invokePaidResource(payload) String
    }

    RateLimiter <|.. PluggableRateLimiter
    RateLimitingAlgorithm <|.. FixedWindowCounterAlgorithm
    RateLimitingAlgorithm <|.. SlidingWindowCounterAlgorithm
    RateLimitPolicyProvider <|.. InMemoryRateLimitPolicyProvider

    PluggableRateLimiter --> RateLimitPolicyProvider
    PluggableRateLimiter --> TimeProvider
    PluggableRateLimiter --> RateLimitingAlgorithm
    PluggableRateLimiter --> RateLimitRule

    InternalBusinessService --> RateLimiter
    InternalBusinessService --> ExternalProviderClient
```
