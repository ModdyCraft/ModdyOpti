package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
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
 * High-performance zero-allocation Entity & BlockEntity occlusion culler.
 * Eliminates hidden underground mobs and occluded chests/signs/banners behind solid walls.
 */
public final class EntityCullingManager {
    private static final BlockPos.MutableBlockPos SCRATCH_POS = new BlockPos.MutableBlockPos();

    private EntityCullingManager() {
    }

    /**
     * Returns true if the entity should be culled (beyond distance or occluded behind solid blocks).
     */
    public static boolean shouldCullEntity(Entity entity, double camX, double camY, double camZ) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.entityCulling || entity == null || entity instanceof Player || entity.isCurrentlyGlowing()) {
            return false;
        }

        double ex = entity.getX();
        double ey = entity.getY() + entity.getBbHeight() * 0.5;
        double ez = entity.getZ();
        double dx = ex - camX;
        double dy = ey - camY;
        double dz = ez - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        // Tighter range for small clutter entities (dropped items & XP orbs)
        double maxDist = (entity instanceof ItemEntity || entity instanceof ExperienceOrb)
                ? Math.min(40.0, cfg.entityCullingMaxDistance)
                : cfg.entityCullingMaxDistance;
        if (distSq > maxDist * maxDist) {
            return true;
        }

        // Never occlusion-cull very close entities
        if (distSq < 49.0) {
            return false;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return false;
        }

        int requiredHits = distSq > 400.0 ? 1 : 2;
        return isOccluded(level, camX, camY, camZ, ex, ey, ez, requiredHits);
    }

    /**
     * Returns true if a BlockEntity (chest, sign, banner, bed, hopper, etc.) is occluded or too far.
     * Never culls beacons, conduits, or end gateways so beams remain visible.
     */
    public static boolean shouldCullBlockEntity(BlockEntity blockEntity, Vec3 cameraPos) {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.blockEntityCulling || blockEntity == null || cameraPos == null) {
            return false;
        }
        if (blockEntity instanceof BeaconBlockEntity
                || blockEntity instanceof ConduitBlockEntity
                || blockEntity instanceof TheEndGatewayBlockEntity) {
            return false;
        }

        BlockPos pos = blockEntity.getBlockPos();
        double bx = pos.getX() + 0.5;
        double by = pos.getY() + 0.5;
        double bz = pos.getZ() + 0.5;

        double dx = bx - cameraPos.x;
        double dy = by - cameraPos.y;
        double dz = bz - cameraPos.z;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = cfg.entityCullingMaxDistance;
        if (distSq > maxDist * maxDist) {
            return true;
        }
        if (distSq < 36.0) {
            return false;
        }

        Level level = blockEntity.getLevel();
        if (level == null) {
            level = Minecraft.getInstance().level;
            if (level == null) {
                return false;
            }
        }

        int requiredHits = distSq > 256.0 ? 1 : 2;
        return isOccluded(level, cameraPos.x, cameraPos.y, cameraPos.z, bx, by, bz, requiredHits);
    }

    private static boolean isOccluded(
            Level level, double x0, double y0, double z0,
            double x1, double y1, double z1, int requiredHits) {
        int solidHits = 0;
        for (int i = 1; i <= 4; i++) {
            double t = i * 0.2;
            int bx = (int) Math.floor(x0 + (x1 - x0) * t);
            int by = (int) Math.floor(y0 + (y1 - y0) * t);
            int bz = (int) Math.floor(z0 + (z1 - z0) * t);
            SCRATCH_POS.set(bx, by, bz);
            BlockState state = level.getBlockState(SCRATCH_POS);
            if (state.isSolidRender() && state.canOcclude()) {
                solidHits++;
                if (solidHits >= requiredHits) {
                    return true;
                }
            }
        }
        return false;
    }
}
