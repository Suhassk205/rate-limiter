package com.ratelimiter.algorithms;

import java.util.HashMap;
import java.util.Map;

/**
 * FixedWindowCounter: Simple, O(1) rate limiting algorithm
 *
 * How it works:
 * - Divide time into fixed windows (e.g., 0-60s, 60-120s, etc.)
 * - For each key, track: { count, windowStart }
 * - When a new request comes in:
 *   a) Check if current time is in the same window as last request
 *   b) If not, reset the counter and start a new window
 *   c) If yes, check if count < limit
 *   d) If allowed, increment count
 *
 * Trade-offs:
 * - O(1) time complexity
 * - O(keys) space complexity (one counter per key)
 * - Can allow burst at window boundary (e.g., if limit is 10/min, might allow 20 requests in 2 seconds at boundary)
 *
 * When to use:
 * - Simple scenarios where edge-case bursts are acceptable
 * - When memory/performance is critical
 * - Interview setting (easy to explain)
 */
public class FixedWindowCounter implements RateLimitAlgorithm {

    private static class WindowEntry {
        int count;
        long windowStart;

        WindowEntry(int count, long windowStart) {
            this.count = count;
            this.windowStart = windowStart;
        }
    }

    private final Map<String, WindowEntry> state;
    private final long window;  // window size in milliseconds
    private final int limit;    // max requests per window

    public FixedWindowCounter(long window, int limit) {
        this.window = window;
        this.limit = limit;
        this.state = new HashMap<>();
    }

    @Override
    public boolean canAllow(String key, long now) {
        WindowEntry entry = state.get(key);

        // First request for this key
        if (entry == null) {
            return true;
        }

        long windowEnd = entry.windowStart + window;

        // If we're still in the same window, check the count
        if (now < windowEnd) {
            return entry.count < limit;
        }

        // We've moved to a new window, so the request is allowed
        return true;
    }

    @Override
    public void recordRequest(String key, long now) {
        WindowEntry entry = state.get(key);

        // First request for this key
        if (entry == null) {
            state.put(key, new WindowEntry(1, now));
            return;
        }

        long windowEnd = entry.windowStart + window;

        // Still in the same window: increment count
        if (now < windowEnd) {
            entry.count++;
        } else {
            // New window: reset counter and window start time
            // Snap to window boundary for consistency
            long newWindowStart = (now / window) * window;
            state.put(key, new WindowEntry(1, newWindowStart));
        }
    }
}
