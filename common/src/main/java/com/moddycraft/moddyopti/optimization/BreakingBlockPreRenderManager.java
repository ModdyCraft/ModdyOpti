package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;

/**
 * Predictive block-face pre-rendering manager.
 * When the player begins breaking a solid block, this marks its chunk section dirty
 * and temporarily treats the breaking block as non-occluding so the 6 adjacent hidden
 * block faces are pre-meshed on the GPU before the block breaks.
 * If the player cancels breaking, the section is re-culled cleanly back to normal.
 */
public final class BreakingBlockPreRenderManager {
    private static volatile boolean active = false;
    private static volatile int breakX = 0;
    private static volatile int breakY = Integer.MIN_VALUE;
    private static volatile int breakZ = 0;

    private BreakingBlockPreRenderManager() {
    }

    public static void onBreakingBlock(BlockPos pos) {
        if (!ModdyOptiConfig.get().predictiveBlockPreRender || pos == null) {
            onStopBreaking();
            return;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (active && x == breakX && y == breakY && z == breakZ) {
            return;
        }

        boolean hadPrev = active;
        int prevX = breakX, prevY = breakY, prevZ = breakZ;

        breakX = x;
        breakY = y;
        breakZ = z;
        active = true;

        if (hadPrev) {
            markNeighborsDirty(prevX, prevY, prevZ);
        }
        markNeighborsDirty(x, y, z);
    }

    public static void onStopBreaking() {
        if (!active) {
            return;
        }
        int prevX = breakX, prevY = breakY, prevZ = breakZ;
        active = false;
        breakY = Integer.MIN_VALUE;
        markNeighborsDirty(prevX, prevY, prevZ);
    }

    /**
     * Thread-safe, zero-allocation check: returns true if {@code pos} is the exact block currently being broken.
     */
    public static boolean isBreakingBlock(BlockPos pos) {
        if (!active || pos == null) {
            return false;
        }
        return pos.getX() == breakX && pos.getY() == breakY && pos.getZ() == breakZ;
    }

    /**
     * Thread-safe, zero-allocation check called by chunk mesh builders.
     * Returns true if the neighbor in the given direction from {@code pos} is currently being broken.
     */
    public static boolean isNeighborBeingBroken(BlockPos pos, Direction dir) {
        if (!active || pos == null || dir == null) {
            return false;
        }
        return (pos.getX() + dir.getStepX()) == breakX
                && (pos.getY() + dir.getStepY()) == breakY
                && (pos.getZ() + dir.getStepZ()) == breakZ;
    }

    private static void markNeighborsDirty(int bx, int by, int bz) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc != null ? mc.level : null;
        if (level == null) {
            return;
        }
        int minSX = SectionPos.blockToSectionCoord(bx - 1);
        int minSY = SectionPos.blockToSectionCoord(by - 1);
        int minSZ = SectionPos.blockToSectionCoord(bz - 1);
        int maxSX = SectionPos.blockToSectionCoord(bx + 1);
        int maxSY = SectionPos.blockToSectionCoord(by + 1);
        int maxSZ = SectionPos.blockToSectionCoord(bz + 1);
        level.setSectionRangeDirty(minSX, minSY, minSZ, maxSX, maxSY, maxSZ);
    }
}
