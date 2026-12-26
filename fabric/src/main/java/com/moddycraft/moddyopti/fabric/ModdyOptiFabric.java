package com.moddycraft.moddyopti.fabric;

import com.moddycraft.moddyopti.ModdyOpti;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class ModdyOptiFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModdyOpti.initClient(
                FabricLoader.getInstance().getGameDir(),
                FabricLoader.getInstance().getConfigDir()
        );
    }
}
