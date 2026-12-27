package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.profile.ProfileManager;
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
 * Real-time client-side Dynamic Lights engine (Off / Fast / Fancy).
 * Illuminates both terrain chunks (LevelRenderer.getLightCoords) and entities (EntityRenderer.getPackedLightCoords)
 * for held items, dropped glowing items, other players, burning entities, and emissive mobs.
 */
public final class DynamicLightsEngine {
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

    private static volatile LightSource[] activeSources = EMPTY;
    private static int tickCounter = 0;
    private static boolean hadActive = false;
    private static long lastSig = 0L;
    private static int prevMinX, prevMinY, prevMinZ, prevMaxX, prevMaxY, prevMaxZ;

    private DynamicLightsEngine() {
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null) {
            clear();
            return;
        }
        int mode = ProfileManager.get().utilities.dynamicLights;
        if (mode <= 0) {
            if (hadActive) {
                activeSources = EMPTY;
                mc.level.setSectionRangeDirty(prevMinX, prevMinY, prevMinZ, prevMaxX, prevMaxY, prevMaxZ);
                hadActive = false;
                lastSig = 0L;
            }
            return;
        }

        tickCounter++;
        if (mode == 1 && (tickCounter % 3) != 0) {
            return;
        }

        ClientLevel level = mc.level;
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        boolean fancy = mode >= 2;

        List<LightSource> found = new ArrayList<>(8);
        for (Entity entity : level.entitiesForRendering()) {
            double dx = entity.getX() - px;
            double dy = entity.getY() - py;
            double dz = entity.getZ() - pz;
            if ((dx * dx + dy * dy + dz * dz) > 48.0 * 48.0) {
                continue;
            }
            int light = getEntityLightLevel(entity, fancy);
            if (light > 0) {
                found.add(new LightSource(entity.getX(), entity.getY() + entity.getBbHeight() * 0.65, entity.getZ(), light));
                if (found.size() >= 16) {
                    break;
                }
            }
        }

        if (found.isEmpty()) {
            if (hadActive) {
                activeSources = EMPTY;
                level.setSectionRangeDirty(prevMinX, prevMinY, prevMinZ, prevMaxX, prevMaxY, prevMaxZ);
                hadActive = false;
                lastSig = 0L;
            }
            return;
        }

        long sig = signature(found);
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

        if (!hadActive || sig != lastSig) {
            if (hadActive) {
                level.setSectionRangeDirty(
                        Math.min(prevMinX, minSX), Math.min(prevMinY, minSY), Math.min(prevMinZ, minSZ),
                        Math.max(prevMaxX, maxSX), Math.max(prevMaxY, maxSY), Math.max(prevMaxZ, maxSZ)
                );
            } else {
                level.setSectionRangeDirty(minSX, minSY, minSZ, maxSX, maxSY, maxSZ);
            }
            prevMinX = minSX;
            prevMinY = minSY;
            prevMinZ = minSZ;
            prevMaxX = maxSX;
            prevMaxY = maxSY;
            prevMaxZ = maxSZ;
            hadActive = true;
            lastSig = sig;
        }
    }

    public static int getLightAt(BlockPos pos) {
        if (pos == null) return 0;
        return getLightAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static int getLightAt(double bx, double by, double bz) {
        LightSource[] sources = activeSources;
        if (sources.length == 0) {
            return 0;
        }
        int maxLight = 0;
        for (int i = 0; i < sources.length; i++) {
            LightSource s = sources[i];
            int lvl = s.level();
            if (lvl <= maxLight) continue;
            double dx = bx - s.x();
            double dy = by - s.y();
            double dz = bz - s.z();
            double distSq = dx * dx + dy * dy + dz * dz;
            double maxRadius = lvl * 1.15;
            if (distSq >= maxRadius * maxRadius) continue;
            int attenuated = lvl - (int) Math.round(Math.sqrt(distSq) * 0.88);
            if (attenuated > maxLight) {
                maxLight = attenuated;
                if (maxLight >= 15) return 15;
            }
        }
        return maxLight;
    }

    public static int getEntityLightLevel(Entity entity, boolean fancy) {
        int light = entity.isOnFire() ? 15 : 0;
        if (entity instanceof LivingEntity living) {
            light = Math.max(light, getItemLight(living.getMainHandItem()));
            light = Math.max(light, getItemLight(living.getOffhandItem()));
        }
        if (fancy) {
            if (entity instanceof ItemEntity item) {
                light = Math.max(light, getItemLight(item.getItem()));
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
        if (stack == null || stack.isEmpty()) return 0;
        return EMISSIVE_ITEMS.getOrDefault(stack.getItem(), 0);
    }

    private static long signature(List<LightSource> list) {
        long h = 17L;
        for (LightSource s : list) {
            h = h * 31L + (long) Math.floor(s.x() * 3.0);
            h = h * 31L + (long) Math.floor(s.y() * 3.0);
            h = h * 31L + (long) Math.floor(s.z() * 3.0);
            h = h * 31L + s.level();
        }
        return h;
    }

    public static void clear() {
        activeSources = EMPTY;
        hadActive = false;
        lastSig = 0L;
    }
}
