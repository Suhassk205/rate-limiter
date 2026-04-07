package com.ratelimiter;

import java.util.List;

/**
 * RateLimiter: Facade for checking rate limits
 *
 * Design Principles:
 * - SRP: Single responsibility is orchestrating multiple limits and returning a decision
 * - DIP: Depends on RateLimitAlgorithm interface, not concrete classes
 * - Simplicity: Public API is intentionally minimal (one method: canAllow)
 *
 * Multiple Limits Per Key:
 * - Each key can have multiple RateLimitConfigs with different algorithms
 * - canAllow() returns true only if ALL limits allow the request
 * - Example: User T1 has both "5 per minute" and "20 per hour" limits
 */
public class RateLimiter {

    private final List<RateLimitConfig> configs;

    public RateLimiter(List<RateLimitConfig> configs) {
        this.configs = configs;
    }

    /**
     * Check if a request is allowed for the given key.
     *
     * Logic:
     * 1. Get current timestamp
     * 2. Check ALL configured limits for this key
     * 3. If any limit denies, return false immediately
     * 4. If all limits allow, record the request in each and return true
     *
     * @param key - The rate limit key (user ID, API key, etc.)
     * @return true if ALL limits allow; false if ANY limit denies
     */
    public boolean canAllow(String key) {
        long now = getCurrentTime();

        // Check phase: verify all limits allow this request
        for (RateLimitConfig config : configs) {
            if (!config.getAlgorithm().canAllow(key, now)) {
                return false; // Denied by at least one limit
            }
        }

        // Record phase: if all limits allow, record the request in each
        for (RateLimitConfig config : configs) {
            config.getAlgorithm().recordRequest(key, now);
        }

        return true;
    }

    /**
     * Get current time in milliseconds.
     * Extracted for testability and consistent timestamping.
     */
    public static long getCurrentTime() {
        return System.currentTimeMillis();
    }
}
