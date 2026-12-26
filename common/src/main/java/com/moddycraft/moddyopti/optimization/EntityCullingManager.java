package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Smart client-side entity and block-entity occlusion culling.
 * Uses a single reusable MutableBlockPos on the render thread to avoid per-frame allocations.
 */
public final class EntityCullingManager {
    private static final BlockPos.MutableBlockPos SCRATCH_POS = new BlockPos.MutableBlockPos();

    private EntityCullingManager() {
    }

    /**
     * Returns true if the entity should be skipped (culled) because it is beyond the culling distance
     * or occluded behind solid opaque blocks from the camera's viewpoint.
     */
    public static boolean shouldCullEntity(Entity entity, double camX, double camY, double camZ) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.entityCulling || entity == null || entity instanceof Player || entity.isCurrentlyGlowing()) {
            return false;
        }

        double dx = entity.getX() - camX;
        double dy = (entity.getY() + entity.getBbHeight() * 0.5) - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = cfg.entityCullingMaxDistance;
        if (distSq > maxDist * maxDist) {
            return true;
        }

        // Never occlusion-cull very close entities
        if (distSq < 64.0) {
            return false;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return false;
        }

        // Lightweight 3-step midpoint occlusion check (zero allocations)
        return isOccluded(level, camX, camY, camZ, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
    }

    private static boolean isOccluded(Level level, double x0, double y0, double z0, double x1, double y1, double z1) {
        int solidHits = 0;
        for (int i = 1; i <= 3; i++) {
            double t = i * 0.25;
            int bx = (int) Math.floor(x0 + (x1 - x0) * t);
            int by = (int) Math.floor(y0 + (y1 - y0) * t);
            int bz = (int) Math.floor(z0 + (z1 - z0) * t);
            SCRATCH_POS.set(bx, by, bz);
            BlockState state = level.getBlockState(SCRATCH_POS);
            if (state.isSolidRender()) {
                solidHits++;
                if (solidHits >= 2) {
                    return true;
                }
            }
        }
        return false;
    }
}
