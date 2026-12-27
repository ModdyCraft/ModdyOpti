package com.moddycraft.moddyopti.platform;

import java.nio.file.Path;

/**
 * Minimal loader abstraction implemented by Fabric, Quilt, Forge, and NeoForge entrypoints.
 */
public interface PlatformBridge {
    Path getGameDir();

    Path getConfigDir();

    String getLoaderName();

    boolean isModLoaded(String modId);
}
