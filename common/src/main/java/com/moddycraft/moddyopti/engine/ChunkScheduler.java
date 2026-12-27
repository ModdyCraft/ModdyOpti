package com.moddycraft.moddyopti.engine;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;

/**
 * Controls async chunk compile queue pressure and CPU thread budget so chunk loading
 * does not stall the render thread.
 */
public final class ChunkScheduler {
    private ChunkScheduler() {
    }

    public static boolean shouldThrottleQueue(int currentQueueSize) {
        ModdyProfile.PerformanceSettings perf = ProfileManager.get().performance;
        int budget = Math.max(32, perf.chunkQueueBudget);
        // Scale queue allowance with configured worker threads
        int scaledBudget = budget + (Math.max(1, perf.chunkBuildThreads) * 12);
        return currentQueueSize > scaledBudget;
    }
}
