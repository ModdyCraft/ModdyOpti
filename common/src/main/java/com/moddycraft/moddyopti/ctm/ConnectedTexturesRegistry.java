package com.moddycraft.moddyopti.ctm;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Base Connected Textures (CTM) registry prepared for glass, stained glass, and bookshelves.
 */
public final class ConnectedTexturesRegistry {
    private static final Set<Block> CTM_BLOCKS = new HashSet<>();

    private ConnectedTexturesRegistry() {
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
    }

    public static boolean isConnectedTextureBlock(Block block) {
        return ModdyOptiConfig.get().connectedTextures && CTM_BLOCKS.contains(block);
    }

    public static Set<Block> getRegisteredBlocks() {
        return Collections.unmodifiableSet(CTM_BLOCKS);
    }
}
