package com.moddycraft.moddyopti.forge;

import com.moddycraft.moddyopti.ModdyOpti;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(ModdyOpti.MOD_ID)
public final class ModdyOptiForge {
    public ModdyOptiForge() {
        if (FMLEnvironment.dist.isClient()) {
            ModdyOpti.initClient(FMLPaths.GAMEDIR.get(), FMLPaths.CONFIGDIR.get());
        }
    }
}
