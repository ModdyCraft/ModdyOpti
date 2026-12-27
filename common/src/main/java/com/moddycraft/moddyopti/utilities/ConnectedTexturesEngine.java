package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.profile.ProfileManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Connected Textures (CTM) & Emissive Textures foundation with Resource Pack discovery.
 */
public final class ConnectedTexturesEngine {
    private static final Set<Block> CTM_BLOCKS = new HashSet<>();
    private static final Set<Block> EMISSIVE_BLOCKS = new HashSet<>();
    private static volatile int discoveredCtmRules = 0;

    private ConnectedTexturesEngine() {
    }

    public static void initDefaults() {
        CTM_BLOCKS.clear();
        CTM_BLOCKS.add(Blocks.GLASS);
        CTM_BLOCKS.add(Blocks.TINTED_GLASS);
        CTM_BLOCKS.add(Blocks.WHITE_STAINED_GLASS);
        CTM_BLOCKS.add(Blocks.ORANGE_STAINED_GLASS);
        CTM_BLOCKS.add(Blocks.BLACK_STAINED_GLASS);
        CTM_BLOCKS.add(Blocks.BOOKSHELF);
        CTM_BLOCKS.add(Blocks.CHISELED_BOOKSHELF);

        EMISSIVE_BLOCKS.clear();
        EMISSIVE_BLOCKS.add(Blocks.GLOWSTONE);
        EMISSIVE_BLOCKS.add(Blocks.SEA_LANTERN);
        EMISSIVE_BLOCKS.add(Blocks.SHROOMLIGHT);
        EMISSIVE_BLOCKS.add(Blocks.MAGMA_BLOCK);
        EMISSIVE_BLOCKS.add(Blocks.CRYING_OBSIDIAN);
        EMISSIVE_BLOCKS.add(Blocks.RESPAWN_ANCHOR);
        EMISSIVE_BLOCKS.add(Blocks.OCHRE_FROGLIGHT);
        EMISSIVE_BLOCKS.add(Blocks.VERDANT_FROGLIGHT);
        EMISSIVE_BLOCKS.add(Blocks.PEARLESCENT_FROGLIGHT);
    }

    public static void onResourceReload(ResourceManager rm) {
        if (rm == null) return;
        try {
            Map<Identifier, Resource> ctm = rm.listResources("optifine/ctm", id -> id.getPath().endsWith(".properties"));
            discoveredCtmRules = ctm.size();
            ModdyOpti.LOGGER.info("[ModdyOpti] ConnectedTexturesEngine scanned {} OptiFine CTM rules.", discoveredCtmRules);
        } catch (Throwable t) {
            discoveredCtmRules = 0;
        }
    }

    public static boolean isConnectedBlock(Block block) {
        return ProfileManager.get().utilities.connectedTextures && CTM_BLOCKS.contains(block);
    }

    public static boolean isEmissiveBlock(Block block) {
        return ProfileManager.get().utilities.emissiveTextures && EMISSIVE_BLOCKS.contains(block);
    }

    public static int getDiscoveredCtmRules() {
        return discoveredCtmRules;
    }

    public static Set<Block> getConnectedBlocks() {
        return Collections.unmodifiableSet(CTM_BLOCKS);
    }
}
