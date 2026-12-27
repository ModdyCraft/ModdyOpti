package com.moddycraft.moddyopti;

import com.moddycraft.moddyopti.platform.PlatformBridge;
import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.shaders.ShaderBridge;
import com.moddycraft.moddyopti.utilities.ConnectedTexturesEngine;
import com.moddycraft.moddyopti.utilities.ModdyKeybinds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main client bootstrapper for ModdyOpti.
 * Decouples the Performance Engine, OptiFine Utilities, Shader Bridge, and ModdyLauncher Profile Sync.
 */
public final class ModdyOpti {
    public static final String MOD_ID = "moddyopti";
    public static final String MOD_NAME = "ModdyOpti";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static volatile boolean initialized = false;
    private static PlatformBridge platform;

    private ModdyOpti() {
    }

    public static void initClient(PlatformBridge bridge) {
        if (initialized) {
            return;
        }
        initialized = true;
        platform = bridge;

        LOGGER.info("[ModdyOpti] Bootstrapping on {} (Minecraft 26.1.2)...", bridge.getLoaderName());
        ProfileManager.load(bridge.getConfigDir());
        ModdyKeybinds.init();
        ConnectedTexturesEngine.initDefaults();
        ShaderBridge.getInstance().init(bridge.getGameDir().resolve("shaderpacks"));

        LOGGER.info("[ModdyOpti] Ready. Active preset={}, Profile={}",
                ProfileManager.get().preset, ProfileManager.getProfilePath());
    }

    public static PlatformBridge getPlatform() {
        return platform;
    }
}
