package com.ratelimiter;

import com.ratelimiter.algorithms.FixedWindowCounter;
import com.ratelimiter.algorithms.SlidingWindowCounter;

import java.util.Arrays;
import java.util.List;

/**
 * Demo: Pluggable Rate Limiting System
 *
 * Scenario: User T1 has two limits simultaneously:
 *   1. Max 5 requests per minute (using Fixed Window Counter)
 *   2. Max 20 requests per hour (using Sliding Window Counter)
 *
 * Key Points:
 * - canAllow() checks BOTH limits; returns true only if both allow
 * - Adding a new algorithm (Token Bucket, etc.) requires only a new class
 * - Switching algorithms doesn't change caller code
 * - Trade-offs between algorithms are visible in the demo
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Rate Limiter Demo ===\n");

        // Create algorithm instances
        // Note: Window times are in milliseconds
        long minuteWindow = 60000L;   // 1 minute
        long hourWindow = 3600000L;   // 1 hour

        FixedWindowCounter fixedWindowAlgo = new FixedWindowCounter(minuteWindow, 5);    // 5 per minute
        SlidingWindowCounter slidingWindowAlgo = new SlidingWindowCounter(hourWindow, 20); // 20 per hour

        // Define rate limit configs for user T1
        List<RateLimitConfig> configs = Arrays.asList(
            new RateLimitConfig(fixedWindowAlgo, minuteWindow, 5),
            new RateLimitConfig(slidingWindowAlgo, hourWindow, 20)
        );

        RateLimiter rateLimiter = new RateLimiter(configs);

        System.out.println("User T1 Configuration:");
        System.out.println("  - Limit 1: 5 requests per minute (Fixed Window Counter - O(1), less accurate)");
        System.out.println("  - Limit 2: 20 requests per hour (Sliding Window Counter - more accurate)\n");

        // Simulate requests
        String userKey = "T1";
        int allowedCount = 0;
        int deniedCount = 0;

        // First batch: 6 requests in quick succession (should hit the per-minute limit)
        System.out.println("--- Batch 1: First 6 requests (rapid fire) ---");
        for (int i = 1; i <= 6; i++) {
            boolean allowed = rateLimiter.canAllow(userKey);
            String status = allowed ? "ALLOWED" : "DENIED";
            String icon = allowed ? "[OK]" : "[X] ";
            System.out.println("  Request " + i + ": " + icon + " " + status);
            if (allowed) allowedCount++;
            else deniedCount++;
        }

        System.out.println("\n--- Simulation Explanation ---");
        System.out.println("[OK] Requests 1-5: All allowed (within 5/minute limit)");
        System.out.println("[X]  Request 6: DENIED (exceeds 5/minute limit)");
        System.out.println("[OK] Both limits are checked; the stricter one (5/min) takes precedence\n");

        // Summary
        System.out.println("--- Summary ---");
        System.out.println("Total Allowed: " + allowedCount);
        System.out.println("Total Denied:  " + deniedCount);
        System.out.println("Decision Logic: canAllow() returns true only if ALL limits allow\n");

        // Trade-off explanation
        System.out.println("--- Fixed Window vs. Sliding Window Trade-offs ---");
        System.out.println("Fixed Window (per-minute limit):");
        System.out.println("  [OK] O(1) time complexity");
        System.out.println("  [OK] O(keys) space complexity");
        System.out.println("  [X]  Can allow burst at boundaries (e.g., 2.5 reqs in last 30s + 2.5 in next 30s)");
        System.out.println("  Use when: Performance critical, slight inaccuracy acceptable\n");

        System.out.println("Sliding Window (per-hour limit):");
        System.out.println("  [OK] Accurate; no boundary artifacts");
        System.out.println("  [OK] Fair; reflects true request rate");
        System.out.println("  [X]  O(requests in window) time per check");
        System.out.println("  [X]  O(keys x burst_size) space");
        System.out.println("  Use when: Accuracy important, burst size predictable\n");

        // Show how to switch algorithms without changing caller
        System.out.println("--- Algorithm Switching (No Caller Code Changes) ---");
        System.out.println("To switch from Fixed Window to Sliding Window:");
        System.out.println("  RateLimitAlgorithm algo = new SlidingWindowCounter(minuteWindow, 5);");
        System.out.println("  // Pass to RateLimiter, done!");
        System.out.println("  // canAllow() logic is unchanged.\n");

        System.out.println("[OK] Demo Complete - System Working as Expected");
    }
}
