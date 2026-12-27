package com.moddycraft.moddyopti.engine;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Auto Render Distance controller:
 * Smoothly lowers render distance when moving fast (e.g. Elytra flight or sprinting/boating)
 * and restores the user's configured distance when stationary.
 */
public final class AutoRenderDistanceController {
    private static int tickCounter = 0;
    private static int activeOffset = 0;
    private static int stationaryTicks = 0;

    private AutoRenderDistanceController() {
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.player == null || mc.options == null) {
            return;
        }
        ModdyProfile profile = ProfileManager.get();
        if (!profile.performance.autoRenderDistance) {
            if (activeOffset != 0) {
                activeOffset = 0;
                mc.options.renderDistance().set(Math.max(2, Math.min(32, profile.general.renderDistance)));
            }
            return;
        }

        tickCounter++;
        if ((tickCounter % 10) != 0) {
            return;
        }

        LocalPlayer player = mc.player;
        Vec3 vel = player.getDeltaMovement();
        double horizSpeed = Math.hypot(vel.x, vel.z);
        boolean fastFlight = player.isFallFlying() || horizSpeed > 0.35;

        int baseDist = Math.max(2, Math.min(32, profile.general.renderDistance));
        int minDist = Math.max(4, Math.min(baseDist, profile.performance.autoRenderDistanceMin));

        if (fastFlight) {
            stationaryTicks = 0;
            int targetOffset = Math.min(4, Math.max(0, baseDist - minDist));
            if (activeOffset < targetOffset) {
                activeOffset++;
                mc.options.renderDistance().set(Math.max(minDist, baseDist - activeOffset));
            }
        } else {
            stationaryTicks++;
            if (stationaryTicks >= 4 && activeOffset > 0) {
                activeOffset--;
                mc.options.renderDistance().set(Math.max(minDist, baseDist - activeOffset));
            }
        }
    }
}
