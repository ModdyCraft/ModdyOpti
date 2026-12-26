package com.moddycraft.moddyopti.quilt;

import com.moddycraft.moddyopti.ModdyOpti;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Quilt client entrypoint (compatible with Quilt Loader's Fabric-compat & quilt.mod.json).
 */
public final class ModdyOptiQuilt implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModdyOpti.initClient(
                FabricLoader.getInstance().getGameDir(),
                FabricLoader.getInstance().getConfigDir()
        );
    }
}
