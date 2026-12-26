package com.moddycraft.moddyopti.neoforge;

import com.moddycraft.moddyopti.ModdyOpti;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(value = ModdyOpti.MOD_ID, dist = Dist.CLIENT)
public final class ModdyOptiNeoForge {
    public ModdyOptiNeoForge() {
        ModdyOpti.initClient(FMLPaths.GAMEDIR.get(), FMLPaths.CONFIGDIR.get());
    }
}
