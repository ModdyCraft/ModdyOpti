package com.moddycraft.moddyopti.quilt;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.platform.PlatformBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class ModdyOptiQuilt implements ClientModInitializer, PlatformBridge {
    @Override
    public void onInitializeClient() {
        ModdyOpti.initClient(this);
    }

    @Override
    public Path getGameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public String getLoaderName() {
        return "Quilt";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
