package com.moddycraft.moddyopti.optimization;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;

/**
 * Client-side Dynamic Lights calculator for emissive held items
 * (torches, lanterns, glowstone, lava buckets, etc.).
 */
public final class DynamicLightsManager {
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
            Map.entry(Items.SPECTRAL_ARROW, 10)
    );

    private DynamicLightsManager() {
    }

    public static int getHeldLightLevel(Player player) {
        if (!ModdyOptiConfig.get().dynamicLights || player == null) {
            return 0;
        }
        int main = getItemLight(player.getMainHandItem());
        int off = getItemLight(player.getOffhandItem());
        return Math.max(main, off);
    }

    public static int getItemLight(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        return EMISSIVE_ITEMS.getOrDefault(stack.getItem(), 0);
    }

    /**
     * Computes attenuated client-side dynamic light contribution at a squared distance from the player.
     */
    public static int computeDynamicLightAtDistanceSq(Player player, double distSq) {
        int base = getHeldLightLevel(player);
        if (base <= 0) {
            return 0;
        }
        int range = Math.max(1, ModdyOptiConfig.get().dynamicLightsRange);
        double dist = Math.sqrt(distSq);
        if (dist >= range) {
            return 0;
        }
        return Math.max(0, (int) Math.round(base * (1.0 - (dist / range))));
    }
}
