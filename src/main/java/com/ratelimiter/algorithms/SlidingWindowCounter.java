package com.ratelimiter.algorithms;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SlidingWindowCounter: More accurate rate limiting, accounts for actual request times
 *
 * How it works:
 * - For each key, maintain a list of request timestamps
 * - When a new request comes in:
 *   a) Remove all timestamps older than (now - window)
 *   b) Check if remaining count < limit
 *   c) If allowed, add timestamp to list
 *
 * Trade-offs:
 * - Accurate; no boundary burst artifacts
 * - Fair; reflects actual request rate
 * - O(requests in window) time complexity per check (but typically small)
 * - O(keys x avg_burst_size) space (stores timestamps)
 *
 * When to use:
 * - When accuracy is important
 * - Scenarios where boundary bursts are unacceptable
 * - Keys don't experience huge bursts (memory reasonable)
 * - Interview setting (shows trade-off thinking)
 */
public class SlidingWindowCounter implements RateLimitAlgorithm {

    private final Map<String, List<Long>> state;  // key -> timestamps
    private final long window;                     // window size in milliseconds
    private final int limit;                       // max requests per window

    public SlidingWindowCounter(long window, int limit) {
        this.window = window;
        this.limit = limit;
        this.state = new HashMap<>();
    }

    @Override
    public boolean canAllow(String key, long now) {
        List<Long> timestamps = state.get(key);

        // First request for this key
        if (timestamps == null) {
            return true;
        }

        // Remove timestamps outside the window
        long windowStart = now - window;
        long recentCount = timestamps.stream()
                .filter(ts -> ts > windowStart)
                .count();

        // Check if we're below the limit
        return recentCount < limit;
    }

    @Override
    public void recordRequest(String key, long now) {
        List<Long> timestamps = state.get(key);

        // First request for this key
        if (timestamps == null) {
            List<Long> newList = new ArrayList<>();
            newList.add(now);
            state.put(key, newList);
            return;
        }

        // Remove timestamps outside the sliding window
        long windowStart = now - window;
        List<Long> filtered = timestamps.stream()
                .filter(ts -> ts > windowStart)
                .collect(Collectors.toList());

        // Add the new timestamp
        filtered.add(now);
        state.put(key, filtered);
    }
}
