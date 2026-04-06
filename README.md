# Pluggable Rate Limiter for External Resource Usage (Java LLD)

This project implements a pluggable, thread-safe rate limiting module that is applied only before calling a paid external provider.

## Problem Fit

Request flow:
1. Client calls your API.
2. Business logic runs in internal service.
3. Only if business logic decides to call external paid resource, rate limiter is checked.
4. If allowed, external call proceeds.
5. If denied, service handles gracefully.

So this limiter protects external resource usage, not inbound client API traffic.

## Class Diagram

See the diagram file: [CLASS_DIAGRAM.md](CLASS_DIAGRAM.md)

## Main Components

- `RateLimiter`: stable interface consumed by internal services.
- `PluggableRateLimiter`: orchestrates policy + algorithm and supports runtime algorithm switch.
- `RateLimitingAlgorithm`: strategy interface. New algorithms plug in without changing business code.
- `FixedWindowCounterAlgorithm`: exact count per aligned fixed window.
- `SlidingWindowCounterAlgorithm`: weighted estimate using current and previous windows.
- `RateLimitPolicyProvider`: resolves rules for a key (tenant/customer/api key/provider).
- `TimeProvider`: clock abstraction for deterministic tests.

## Supported Limits

You can configure multiple limits per key, for example:
- 100 requests per minute
- 1000 requests per hour

Both are enforced atomically for each attempted external call.

## Example Tenant Policy

Tenant `T1` configured with max 5 external calls per minute.

In demo:
- Requests that do not require external call skip rate limiter.
- Requests requiring external call invoke rate limiter first.
- On denial, service returns graceful fallback response.

## How to Run

From project root:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out com.example.ratelimiter.demo.DemoApplication
```

## Key Design Decisions

1. Strategy pattern for algorithms
- Open/Closed principle: add Token Bucket, Leaky Bucket, Sliding Log by implementing `RateLimitingAlgorithm` only.

2. Policy provider abstraction
- Single Responsibility: rule retrieval is separated from counting logic.
- Lets you swap in DB/Redis/config service implementations later.

3. Thread safety
- Per-key lock ensures multi-rule checks and increments are atomic for that key.
- Concurrent maps provide scalable key-level concurrency.

4. Testability
- `TimeProvider` enables deterministic algorithm tests.
- Clear pure interfaces make mocking straightforward.

5. External-call-only enforcement
- The limiter is invoked inside business logic only when external call branch is selected.

## Fixed Window vs Sliding Window Counter

### Fixed Window Counter
Pros:
- Very simple and fast.
- Lower memory overhead.

Cons:
- Boundary burst issue: client can send near limit at end of one window and again at start of next window.

### Sliding Window Counter
Pros:
- Smoother limiting behavior.
- Reduces boundary bursts compared to fixed window.

Cons:
- Slightly more computation.
- Approximation (weighted estimate) rather than exact per-request timestamp history.

## Extending with New Algorithms

Add a new class implementing `RateLimitingAlgorithm` and switch via:

```java
limiter.switchAlgorithm(new TokenBucketAlgorithm());
```

No change is needed in `InternalBusinessService` business flow.
