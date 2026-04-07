package com.ratelimiter;

import com.ratelimiter.algorithms.RateLimitAlgorithm;
import java.util.List;

/**
 * RateLimitConfig: Describes a single rate limit rule
 *
 * SRP: Each config represents one limit boundary.
 * Multiple configs per key allows limits like "5/min AND 20/hour" simultaneously.
 */
public class RateLimitConfig {

    /**
     * The algorithm instance to use for this limit.
     * Strategy Pattern: Can be swapped without changing RateLimiter logic.
     */
    private final RateLimitAlgorithm algorithm;

    /**
     * Time window in milliseconds (e.g., 60000 for 1 minute, 3600000 for 1 hour)
     * Passed to algorithm for state management.
     */
    private final long window;

    /**
     * Maximum number of requests allowed within the window.
     */
    private final int limit;

    public RateLimitConfig(RateLimitAlgorithm algorithm, long window, int limit) {
        this.algorithm = algorithm;
        this.window = window;
        this.limit = limit;
    }

    public RateLimitAlgorithm getAlgorithm() {
        return algorithm;
    }

    public long getWindow() {
        return window;
    }

    public int getLimit() {
        return limit;
    }
}
