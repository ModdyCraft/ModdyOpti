package com.moddycraft.moddyopti.engine;

import java.util.Arrays;

/**
 * Zero-allocation rolling frame-time tracker computing live FPS, 1% Low FPS, and JVM RAM stats.
 */
public final class FrameMetricsTracker {
    private static final int WINDOW = 240;
    private static final long[] FRAME_TIMES_NS = new long[WINDOW];
    private static final long[] SORT_BUFFER = new long[WINDOW];

    private static int cursor = 0;
    private static int count = 0;
    private static long lastFrameNs = 0L;
    private static long lastComputeMs = 0L;

    private static volatile int currentFps = 0;
    private static volatile int onePercentLowFps = 0;
    private static volatile long usedRamMb = 0L;
    private static volatile long maxRamMb = 1L;

    private FrameMetricsTracker() {
    }

    public static void onFrameEnd() {
        long nowNs = System.nanoTime();
        if (lastFrameNs != 0L) {
            long dt = Math.max(100_000L, nowNs - lastFrameNs);
            FRAME_TIMES_NS[cursor] = dt;
            cursor = (cursor + 1) % WINDOW;
            if (count < WINDOW) {
                count++;
            }
        }
        lastFrameNs = nowNs;

        long nowMs = System.currentTimeMillis();
        if (nowMs - lastComputeMs >= 250L && count > 0) {
            lastComputeMs = nowMs;
            recompute();
        }
    }

    private static void recompute() {
        int n = count;
        System.arraycopy(FRAME_TIMES_NS, 0, SORT_BUFFER, 0, n);
        Arrays.sort(SORT_BUFFER, 0, n);

        long totalNs = 0L;
        for (int i = 0; i < n; i++) {
            totalNs += SORT_BUFFER[i];
        }
        double avgNs = (double) totalNs / (double) n;
        currentFps = avgNs > 0.0 ? (int) Math.round(1_000_000_000.0 / avgNs) : 0;

        // 1% low = average of the slowest 1% of frames (at least 1 frame)
        int slowCount = Math.max(1, n / 100);
        long slowTotalNs = 0L;
        for (int i = n - slowCount; i < n; i++) {
            slowTotalNs += SORT_BUFFER[i];
        }
        double slowAvgNs = (double) slowTotalNs / (double) slowCount;
        onePercentLowFps = slowAvgNs > 0.0 ? (int) Math.round(1_000_000_000.0 / slowAvgNs) : 0;

        Runtime rt = Runtime.getRuntime();
        maxRamMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
        usedRamMb = Math.max(0L, (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
    }

    public static int getFps() {
        return currentFps;
    }

    public static int getOnePercentLowFps() {
        return onePercentLowFps;
    }

    public static long getUsedRamMb() {
        return usedRamMb;
    }

    public static long getMaxRamMb() {
        return maxRamMb;
    }

    public static int getRamPercent() {
        return (int) Math.min(100L, (usedRamMb * 100L) / Math.max(1L, maxRamMb));
    }
}
