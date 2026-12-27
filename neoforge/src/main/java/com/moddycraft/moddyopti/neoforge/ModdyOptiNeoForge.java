package com.moddycraft.moddyopti.neoforge;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.platform.PlatformBridge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

@Mod(value = ModdyOpti.MOD_ID, dist = Dist.CLIENT)
public final class ModdyOptiNeoForge implements PlatformBridge {
    public ModdyOptiNeoForge() {
        ModdyOpti.initClient(this);
    }

    @Override
    public Path getGameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public String getLoaderName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
