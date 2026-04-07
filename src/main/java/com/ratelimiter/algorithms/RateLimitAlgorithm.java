package com.ratelimiter.algorithms;

/**
 * RateLimitAlgorithm interface
 *
 * Strategy Pattern: Defines the contract all rate limiting algorithms must implement.
 * This allows algorithms to be swappable without changing the caller's code.
 *
 * Each algorithm encapsulates:
 * - How state is tracked (counter, timestamps, tokens, etc.)
 * - The logic for deciding allow/deny
 * - When and how to reset state
 */
public interface RateLimitAlgorithm {

    /**
     * Check if a request is allowed for the given key at the current time.
     *
     * @param key - The rate limit key (e.g., user ID, API key)
     * @param now - Current timestamp in milliseconds
     * @return true if the request is allowed, false if denied
     */
    boolean canAllow(String key, long now);

    /**
     * Record that a request was made for the given key.
     * Called only if canAllow() returned true.
     *
     * @param key - The rate limit key
     * @param now - Current timestamp in milliseconds
     */
    void recordRequest(String key, long now);
}
