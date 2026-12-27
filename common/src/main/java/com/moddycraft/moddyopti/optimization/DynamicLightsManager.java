package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Real-time client-side Dynamic Lights engine (OptiFine-style).
 * Tracks held emissive items, dropped glowing items, burning entities, and emissive mobs,
 * and marks affected chunk sections dirty so terrain & caves illuminate immediately.
 */
public final class DynamicLightsManager {
    private static final LightSource[] EMPTY = new LightSource[0];

    private static final Map<Item, Integer> EMISSIVE_ITEMS = Map.ofEntries(
            Map.entry(Items.TORCH, 14),
            Map.entry(Items.SOUL_TORCH, 10),
            Map.entry(Items.REDSTONE_TORCH, 7),
            Map.entry(Items.LANTERN, 15),
            Map.entry(Items.SOUL_LANTERN, 10),
            Map.entry(Items.GLOWSTONE, 15),
            Map.entry(Items.GLOWSTONE_DUST, 10),
            Map.entry(Items.SEA_LANTERN, 15),
            Map.entry(Items.SHROOMLIGHT, 15),
            Map.entry(Items.JACK_O_LANTERN, 15),
            Map.entry(Items.LAVA_BUCKET, 15),
            Map.entry(Items.BLAZE_ROD, 12),
            Map.entry(Items.BLAZE_POWDER, 10),
            Map.entry(Items.END_ROD, 14),
            Map.entry(Items.GLOW_BERRIES, 12),
            Map.entry(Items.GLOW_INK_SAC, 10),
            Map.entry(Items.SPECTRAL_ARROW, 10),
            Map.entry(Items.CAMPFIRE, 15),
            Map.entry(Items.SOUL_CAMPFIRE, 10),
            Map.entry(Items.BEACON, 15),
            Map.entry(Items.CONDUIT, 15),
            Map.entry(Items.MAGMA_BLOCK, 9),
            Map.entry(Items.OCHRE_FROGLIGHT, 15),
            Map.entry(Items.VERDANT_FROGLIGHT, 15),
            Map.entry(Items.PEARLESCENT_FROGLIGHT, 15),
            Map.entry(Items.CRYING_OBSIDIAN, 10),
            Map.entry(Items.ENCHANTED_GOLDEN_APPLE, 10),
            Map.entry(Items.TOTEM_OF_UNDYING, 8)
    );

    public record LightSource(double x, double y, double z, int level) {
    }

    // Lock-free snapshot read by chunk-builder threads and main render thread
    private static volatile LightSource[] activeSources = EMPTY;

    private static int tickCounter = 0;
    private static int lastMinSecX, lastMinSecY, lastMinSecZ;
    private static int lastMaxSecX, lastMaxSecY, lastMaxSecZ;
    private static boolean hadActiveSources = false;
    private static long lastSignature = 0L;

    private DynamicLightsManager() {
    }

    /**
     * Updates active dynamic light sources each client tick and triggers chunk section lighting rebuilds.
     */
    public static void tick(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null) {
            clear();
            return;
        }

        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.dynamicLights || cfg.dynamicLightsMode <= 0) {
            if (hadActiveSources) {
                activeSources = EMPTY;
                markRangeDirty(mc.level, lastMinSecX, lastMinSecY, lastMinSecZ, lastMaxSecX, lastMaxSecY, lastMaxSecZ);
                hadActiveSources = false;
                lastSignature = 0L;
            }
            return;
        }

        tickCounter++;
        // FAST mode updates every 3 ticks; FANCY mode updates every tick
        if (cfg.dynamicLightsMode == 1 && (tickCounter % 3) != 0) {
            return;
        }

        ClientLevel level = mc.level;
        List<LightSource> found = new ArrayList<>(8);

        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();

        for (Entity entity : level.entitiesForRendering()) {
            double dx = entity.getX() - px;
            double dy = entity.getY() - py;
            double dz = entity.getZ() - pz;
            if ((dx * dx + dy * dy + dz * dz) > 48.0 * 48.0) {
                continue;
            }

            int light = getEntityLightLevel(entity, cfg.dynamicLightsMode >= 2);
            if (light > 0) {
                found.add(new LightSource(entity.getX(), entity.getY() + entity.getBbHeight() * 0.65, entity.getZ(), light));
                if (found.size() >= 16) {
                    break;
                }
            }
        }

        if (found.isEmpty()) {
            if (hadActiveSources) {
                activeSources = EMPTY;
                markRangeDirty(level, lastMinSecX, lastMinSecY, lastMinSecZ, lastMaxSecX, lastMaxSecY, lastMaxSecZ);
                hadActiveSources = false;
                lastSignature = 0L;
            }
            return;
        }

        long sig = computeSignature(found);
        LightSource[] next = found.toArray(new LightSource[0]);
        activeSources = next;

        int minSX = Integer.MAX_VALUE, minSY = Integer.MAX_VALUE, minSZ = Integer.MAX_VALUE;
        int maxSX = Integer.MIN_VALUE, maxSY = Integer.MIN_VALUE, maxSZ = Integer.MIN_VALUE;

        for (LightSource s : next) {
            int r = s.level();
            minSX = Math.min(minSX, SectionPos.blockToSectionCoord((int) Math.floor(s.x() - r)));
            minSY = Math.min(minSY, SectionPos.blockToSectionCoord((int) Math.floor(s.y() - r)));
            minSZ = Math.min(minSZ, SectionPos.blockToSectionCoord((int) Math.floor(s.z() - r)));
            maxSX = Math.max(maxSX, SectionPos.blockToSectionCoord((int) Math.ceil(s.x() + r)));
            maxSY = Math.max(maxSY, SectionPos.blockToSectionCoord((int) Math.ceil(s.y() + r)));
            maxSZ = Math.max(maxSZ, SectionPos.blockToSectionCoord((int) Math.ceil(s.z() + r)));
        }

        if (!hadActiveSources || sig != lastSignature) {
            if (hadActiveSources) {
                // Dirty union of previous and new bounds so old lit blocks darken cleanly
                int uMinX = Math.min(lastMinSecX, minSX);
                int uMinY = Math.min(lastMinSecY, minSY);
                int uMinZ = Math.min(lastMinSecZ, minSZ);
                int uMaxX = Math.max(lastMaxSecX, maxSX);
                int uMaxY = Math.max(lastMaxSecY, maxSY);
                int uMaxZ = Math.max(lastMaxSecZ, maxSZ);
                markRangeDirty(level, uMinX, uMinY, uMinZ, uMaxX, uMaxY, uMaxZ);
            } else {
                markRangeDirty(level, minSX, minSY, minSZ, maxSX, maxSY, maxSZ);
            }
            lastMinSecX = minSX;
            lastMinSecY = minSY;
            lastMinSecZ = minSZ;
            lastMaxSecX = maxSX;
            lastMaxSecY = maxSY;
            lastMaxSecZ = maxSZ;
            hadActiveSources = true;
            lastSignature = sig;
        }
    }

    /**
     * Thread-safe, zero-allocation dynamic light lookup called from LevelRenderer.getLightCoords.
     */
    public static int getDynamicLightLevel(BlockPos pos) {
        if (pos == null) {
            return 0;
        }
        return getDynamicLightLevel(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /**
     * Thread-safe, zero-allocation dynamic light lookup at arbitrary world coordinates (blocks & entities).
     */
    public static int getDynamicLightLevel(double bx, double by, double bz) {
        LightSource[] sources = activeSources;
        if (sources.length == 0) {
            return 0;
        }

        int maxLight = 0;
        for (int i = 0; i < sources.length; i++) {
            LightSource s = sources[i];
            int lvl = s.level();
            if (lvl <= maxLight) {
                continue;
            }
            double dx = bx - s.x();
            double dy = by - s.y();
            double dz = bz - s.z();
            double distSq = dx * dx + dy * dy + dz * dz;
            double maxRadius = lvl * 1.15;
            if (distSq >= maxRadius * maxRadius) {
                continue;
            }
            int attenuated = lvl - (int) Math.round(Math.sqrt(distSq) * 0.88);
            if (attenuated > maxLight) {
                maxLight = attenuated;
                if (maxLight >= 15) {
                    return 15;
                }
            }
        }
        return maxLight;
    }

    public static int getEntityLightLevel(Entity entity, boolean fancy) {
        int light = 0;
        if (entity.isOnFire()) {
            light = 15;
        }
        if (entity instanceof LivingEntity living) {
            light = Math.max(light, getItemLight(living.getMainHandItem()));
            light = Math.max(light, getItemLight(living.getOffhandItem()));
        }
        if (fancy) {
            if (entity instanceof ItemEntity itemEntity) {
                light = Math.max(light, getItemLight(itemEntity.getItem()));
            } else if (entity instanceof Blaze) {
                light = Math.max(light, 12);
            } else if (entity instanceof MagmaCube) {
                light = Math.max(light, 9);
            } else if (entity instanceof SpectralArrow) {
                light = Math.max(light, 10);
            }
        }
        return light;
    }

    public static int getItemLight(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        return EMISSIVE_ITEMS.getOrDefault(stack.getItem(), 0);
    }

    private static long computeSignature(List<LightSource> sources) {
        long h = 17L;
        for (LightSource s : sources) {
            // Finer 1/3 block quantization for smoother cave lighting updates
            long qx = (long) Math.floor(s.x() * 3.0);
            long qy = (long) Math.floor(s.y() * 3.0);
            long qz = (long) Math.floor(s.z() * 3.0);
            h = h * 31L + qx;
            h = h * 31L + qy;
            h = h * 31L + qz;
            h = h * 31L + s.level();
        }
        return h;
    }

    private static void markRangeDirty(ClientLevel level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        level.setSectionRangeDirty(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static void clear() {
        activeSources = EMPTY;
        hadActiveSources = false;
        lastSignature = 0L;
    }
}
