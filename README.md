# rate-limiter

A production-ready, pluggable rate limiting system for external resource usage. Built with Java, zero external dependencies, and clean SOLID design.

## Overview

This system controls whether your application is allowed to call an external resource (API, database, etc.) based on configurable rate limits. It supports:

- **Multiple algorithms**: Fixed Window Counter, Sliding Window Counter (easily extensible to Token Bucket, Leaky Bucket, etc.)
- **Multiple limits per key**: Each key (user, tenant, API key) can have multiple simultaneous limits (e.g., "5 per minute AND 20 per hour")
- **Strategy Pattern**: Swap algorithms without changing caller code
- **SOLID Design**: Single Responsibility, Open/Closed, Dependency Inversion

## Quick Start

### Prerequisites

- Java 11+
- Maven 3.6+

### Build and Run

```bash
# Compile the project
mvn compile

# Run the demo
mvn exec:java -Dexec.mainClass="com.ratelimiter.Main"

# Build a runnable JAR
mvn package
java -jar out/rate-limiter.jar
```

This runs a demo showing User T1 with two limits:

- 5 requests per minute (Fixed Window)
- 20 requests per hour (Sliding Window)

## Architecture

### Core Components

**1. RateLimitAlgorithm Interface** (`algorithms/RateLimitAlgorithm.java`)

- Contract all algorithms implement: `canAllow(key, now)` and `recordRequest(key, now)`
- Encapsulates state management and decision logic

**2. RateLimitConfig Class** (`RateLimitConfig.java`)

- Describes one rate limit rule: algorithm instance, window size, limit
- Multiple configs per key enable concurrent limits

**3. RateLimiter Facade** (`RateLimiter.java`)

- Simple public API: `canAllow(String key): boolean`
- Orchestrates multiple limits; returns true only if ALL allow
- Dependency Injection: accepts algorithm instances at construction time

### File Structure

```
src/main/java/com/ratelimiter/
├── Main.java                              (demo & orchestration)
├── RateLimiter.java                       (RateLimiter facade)
├── RateLimitConfig.java                   (config type)
└── algorithms/
    ├── RateLimitAlgorithm.java            (interface)
    ├── FixedWindowCounter.java            (Fixed Window implementation)
    └── SlidingWindowCounter.java          (Sliding Window implementation)
```

## Usage Example

```java
import com.ratelimiter.RateLimiter;
import com.ratelimiter.RateLimitConfig;
import com.ratelimiter.algorithms.FixedWindowCounter;
import com.ratelimiter.algorithms.SlidingWindowCounter;

import java.util.Arrays;

// Create algorithm instances
FixedWindowCounter fixedWindowAlgo = new FixedWindowCounter(60000, 5);     // 5 per minute
SlidingWindowCounter slidingWindowAlgo = new SlidingWindowCounter(3600000, 20); // 20 per hour

// Configure limits
RateLimiter rateLimiter = new RateLimiter(Arrays.asList(
    new RateLimitConfig(fixedWindowAlgo, 60000, 5),
    new RateLimitConfig(slidingWindowAlgo, 3600000, 20)
));

// Use in business logic
if (rateLimiter.canAllow("user123")) {
    // External call is allowed
    callExternalAPI();
} else {
    // Rate limit exceeded; reject or queue request
    throw new RuntimeException("Rate limit exceeded");
}
```

## Algorithm Comparison

### Fixed Window Counter

- **Time Complexity**: O(1)
- **Space Complexity**: O(keys)
- **Accuracy**: Good for steady-state; can burst at window boundaries
- **Use When**: Performance is critical, slight inaccuracy acceptable
- **Example**: First half of minute: 5 requests allowed. Second half: 5 allowed. Total: 10 at boundary.

### Sliding Window Counter

- **Time Complexity**: O(requests in window)
- **Space Complexity**: O(keys × average_burst_size)
- **Accuracy**: Precise; no boundary artifacts
- **Use When**: Accuracy is important, burst size is predictable
- **Example**: Maintains timestamps; filters old ones. No boundary spikes.

## Design Decisions (SOLID Principles)

### Strategy Pattern (Open/Closed Principle)

- Algorithm implementations are pluggable
- Adding Token Bucket, Leaky Bucket, or Sliding Log requires only a new class implementing `RateLimitAlgorithm`
- `RateLimiter` doesn't change

### Single Responsibility Principle

- Each algorithm owns its own state management
- `RateLimiter` only orchestrates multiple limits
- No mixed concerns

### Dependency Inversion Principle

- `RateLimiter` depends on `RateLimitAlgorithm` interface, not concrete classes
- Algorithm instances are passed at construction time
- Enables testing and algorithm swapping

### Interface Segregation Principle

- `RateLimitAlgorithm` interface is minimal: two methods
- Callers use `RateLimiter.canAllow()` only; no direct interaction with algorithms

## Extensibility

**Adding a new algorithm (e.g., Token Bucket):**

```java
public class TokenBucketCounter implements RateLimitAlgorithm {

    @Override
    public boolean canAllow(String key, long now) {
        // Token Bucket logic
        return true;
    }

    @Override
    public void recordRequest(String key, long now) {
        // Deduct token
    }
}

// Use it:
RateLimitAlgorithm algo = new TokenBucketCounter(window, limit);
RateLimiter limiter = new RateLimiter(List.of(new RateLimitConfig(algo, window, limit)));
```

No changes to `RateLimiter` or caller code required.

## Key Features

- **Zero External Dependencies** — Pure Java, no third-party libraries
- **Type-Safe** — Java interfaces enforce contracts at compile time
- **Extensible** — Add algorithms without modifying existing code
- **Simple API** — One method: `canAllow(String key): boolean`
- **Multiple Limits** — Support concurrent limits per key
- **SOLID Design** — S, O, D, I principles applied
- **Efficient** — O(1) for Fixed Window, O(n) for Sliding Window
- **Interview-Ready** — Clean code, clear trade-offs, simple explanations

## Non-Functional Properties

- **Thread-Safe**: Can be made thread-safe by using `ConcurrentHashMap` and `synchronized` where needed
- **Memory-Efficient**: Fixed Window uses O(keys); Sliding Window uses O(keys × burst_size)
- **Low Latency**: No I/O, no async — decisions are instant
- **In-Memory**: State lives in RAM; no external storage (easy to add persistence layer later)

## Testing & Verification

```bash
# Compile
mvn compile

# Run demo — verify output shows 5 allowed, 1 denied
mvn exec:java -Dexec.mainClass="com.ratelimiter.Main"

# Build JAR
mvn package
java -jar out/rate-limiter.jar
```

Expected output:
```
=== Rate Limiter Demo ===

User T1 Configuration:
  - Limit 1: 5 requests per minute (Fixed Window Counter - O(1), less accurate)
  - Limit 2: 20 requests per hour (Sliding Window Counter - more accurate)

--- Batch 1: First 6 requests (rapid fire) ---
  Request 1: [OK] ALLOWED
  Request 2: [OK] ALLOWED
  Request 3: [OK] ALLOWED
  Request 4: [OK] ALLOWED
  Request 5: [OK] ALLOWED
  Request 6: [X]  DENIED
```

## Spec Compliance

- System decides whether external call is allowed/denied
- Multiple rate limiting algorithms supported
- Fixed Window Counter implemented
- Sliding Window Counter implemented
- Design allows plugging in future algorithms
- Supports per-customer, per-tenant, per-API-key, per-provider limiting
- Simple interface for internal services
- SOLID principles applied
- Extensible design
- Efficient: O(1) and O(n) algorithms
- Testable: Pure logic, no side effects

## Trade-offs Explained

| Scenario                                        | Recommendation                                   |
| ----------------------------------------------- | ------------------------------------------------ |
| High-traffic API with performance requirements  | Fixed Window (O(1))                              |
| Financial/strict limits where accuracy critical | Sliding Window (more precise)                    |
| Need both?                                      | Use both simultaneously (different keys/configs) |
| Future growth?                                  | Design is pluggable; add Token Bucket when needed|
