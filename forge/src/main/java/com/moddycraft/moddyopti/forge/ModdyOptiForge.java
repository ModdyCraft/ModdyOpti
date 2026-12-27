package com.moddycraft.moddyopti.forge;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.platform.PlatformBridge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;

@Mod(ModdyOpti.MOD_ID)
public final class ModdyOptiForge implements PlatformBridge {
    public ModdyOptiForge() {
        if (FMLEnvironment.dist.isClient()) {
            ModdyOpti.initClient(this);
        }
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
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.isLoaded(modId);
    }
}
