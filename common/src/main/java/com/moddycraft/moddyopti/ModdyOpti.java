package com.moddycraft.moddyopti;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.cosmetics.ModdyCosmeticsHook;
import com.moddycraft.moddyopti.ctm.ConnectedTexturesRegistry;
import com.moddycraft.moddyopti.input.ModdyOptiKeybinds;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Main client-side entry point for ModdyOpti.
 * Designed to be loader-agnostic and standalone for ModdyLauncher injection.
 */
public final class ModdyOpti {
    public static final String MOD_ID = "moddyopti";
    public static final String MOD_NAME = "ModdyOpti";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static volatile boolean initialized = false;
    private static Path gameDir;
    private static Path configDir;

    private ModdyOpti() {
    }

    public static void initClient(Path gameDirectory, Path configDirectory) {
        if (initialized) {
            return;
        }
        initialized = true;
        gameDir = gameDirectory;
        configDir = configDirectory;

        LOGGER.info("[ModdyOpti] Initializing ModdyOpti for Minecraft 26.1.2...");

        ModdyOptiConfig.load(configDir.resolve("moddyopti.json"));
        ModdyOptiKeybinds.init();
        ShaderPackManager.getInstance().init(gameDir.resolve("shaderpacks"));
        ConnectedTexturesRegistry.initDefaults();
        ModdyCosmeticsHook.init(gameDir);

        LOGGER.info("[ModdyOpti] Ready. CustomBranding={}, Shaders={}, EntityCulling={}, DynamicLights={}",
                ModdyOptiConfig.get().customBranding,
                ModdyOptiConfig.get().shadersEnabled,
                ModdyOptiConfig.get().entityCulling,
                ModdyOptiConfig.get().dynamicLights);
    }

    public static Path getGameDir() {
        return gameDir != null ? gameDir : Path.of(".");
    }

    public static Path getConfigDir() {
        return configDir != null ? configDir : Path.of("config");
    }
}
