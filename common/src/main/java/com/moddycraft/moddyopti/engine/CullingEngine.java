package com.moddycraft.moddyopti.engine;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Aggressive zero-allocation culling engine:
 * - Entity distance & 4-step solid occlusion culling (skips underground/behind-wall mobs).
 * - BlockEntity distance & occlusion culling (skips occluded chests, signs, banners, etc.).
 * - Adaptive particle cap & distance culling.
 */
public final class CullingEngine {
    private static final BlockPos.MutableBlockPos SCRATCH_POS = new BlockPos.MutableBlockPos();
    private static int estimatedParticles = 0;

    private CullingEngine() {
    }

    public static void onTick() {
        estimatedParticles = Math.max(0, (int) (estimatedParticles * 0.82f));
    }

    public static boolean shouldCullEntity(Entity entity, double camX, double camY, double camZ) {
        ModdyProfile.PerformanceSettings perf = ProfileManager.get().performance;
        if (!perf.entityCulling || entity == null || entity instanceof Player || entity.isCurrentlyGlowing()) {
            return false;
        }

        double ex = entity.getX();
        double ey = entity.getY() + entity.getBbHeight() * 0.5;
        double ez = entity.getZ();
        double dx = ex - camX;
        double dy = ey - camY;
        double dz = ez - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = (entity instanceof ItemEntity || entity instanceof ExperienceOrb)
                ? Math.min(40.0, perf.entityCullingDistance)
                : perf.entityCullingDistance;
        if (distSq > maxDist * maxDist) {
            return true;
        }
        if (!perf.caveOcclusionCulling || distSq < 49.0) {
            return false;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return false;
        }
        int requiredHits = distSq > 400.0 ? 1 : 2;
        return isOccluded(level, camX, camY, camZ, ex, ey, ez, requiredHits);
    }

    public static boolean shouldCullBlockEntity(BlockEntity be, Vec3 cameraPos) {
        ModdyProfile.PerformanceSettings perf = ProfileManager.get().performance;
        if (!perf.blockEntityCulling || be == null || cameraPos == null) {
            return false;
        }
        if (be instanceof BeaconBlockEntity || be instanceof ConduitBlockEntity || be instanceof TheEndGatewayBlockEntity) {
            return false;
        }

        BlockPos pos = be.getBlockPos();
        double bx = pos.getX() + 0.5;
        double by = pos.getY() + 0.5;
        double bz = pos.getZ() + 0.5;
        double dx = bx - cameraPos.x;
        double dy = by - cameraPos.y;
        double dz = bz - cameraPos.z;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = perf.entityCullingDistance;
        if (distSq > maxDist * maxDist) {
            return true;
        }
        if (!perf.caveOcclusionCulling || distSq < 36.0) {
            return false;
        }

        Level level = be.getLevel();
        if (level == null) {
            level = Minecraft.getInstance().level;
            if (level == null) {
                return false;
            }
        }
        int requiredHits = distSq > 256.0 ? 1 : 2;
        return isOccluded(level, cameraPos.x, cameraPos.y, cameraPos.z, bx, by, bz, requiredHits);
    }

    public static boolean shouldSkipParticle(double x, double y, double z) {
        ModdyProfile profile = ProfileManager.get();
        if (profile.quality.particles == 0 && estimatedParticles > 150) {
            return true;
        }
        int fps = FrameMetricsTracker.getFps();
        boolean lowFps = fps > 0 && fps < 45;
        int cap = lowFps ? Math.max(200, profile.performance.maxParticles / 2) : profile.performance.maxParticles;
        if (estimatedParticles >= cap) {
            return true;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null) {
            Vec3 cam = mc.gameRenderer.getMainCamera().position();
            double dx = x - cam.x;
            double dy = y - cam.y;
            double dz = z - cam.z;
            double maxDist = lowFps ? 28.0 : 48.0;
            if ((dx * dx + dy * dy + dz * dz) > maxDist * maxDist) {
                return true;
            }
        }

        estimatedParticles++;
        return false;
    }

    private static boolean isOccluded(
            Level level, double x0, double y0, double z0,
            double x1, double y1, double z1, int requiredHits) {
        int hits = 0;
        for (int i = 1; i <= 4; i++) {
            double t = i * 0.2;
            SCRATCH_POS.set(
                    (int) Math.floor(x0 + (x1 - x0) * t),
                    (int) Math.floor(y0 + (y1 - y0) * t),
                    (int) Math.floor(z0 + (z1 - z0) * t)
            );
            BlockState state = level.getBlockState(SCRATCH_POS);
            if (state.isSolidRender() && state.canOcclude()) {
                hits++;
                if (hits >= requiredHits) {
                    return true;
                }
            }
        }
        return false;
    }
}
