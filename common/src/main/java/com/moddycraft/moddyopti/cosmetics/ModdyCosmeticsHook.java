package com.moddycraft.moddyopti.cosmetics;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Hook prepared for ModdyLauncher to provide local custom skins and capes
 * via environment variables (MODDYLAUNCHER_SKIN_PATH / MODDYLAUNCHER_CAPE_PATH)
 * or the local moddy_cosmetics/ directory.
 */
public final class ModdyCosmeticsHook {
    public static final String ENV_SKIN_PATH = "MODDYLAUNCHER_SKIN_PATH";
    public static final String ENV_CAPE_PATH = "MODDYLAUNCHER_CAPE_PATH";

    private static Path localSkinPath;
    private static Path localCapePath;

    private ModdyCosmeticsHook() {
    }

    public static void init(Path gameDir) {
        if (!ModdyOptiConfig.get().customCapesAndSkins) {
            return;
        }
        localSkinPath = resolvePath(System.getenv(ENV_SKIN_PATH), gameDir.resolve("moddy_cosmetics/skin.png"));
        localCapePath = resolvePath(System.getenv(ENV_CAPE_PATH), gameDir.resolve("moddy_cosmetics/cape.png"));

        if (localSkinPath != null) {
            ModdyOpti.LOGGER.info("[ModdyOpti] Custom local skin detected: {}", localSkinPath);
        }
        if (localCapePath != null) {
            ModdyOpti.LOGGER.info("[ModdyOpti] Custom local cape detected: {}", localCapePath);
        }
    }

    public static Optional<Path> getLocalSkinPath() {
        return ModdyOptiConfig.get().customCapesAndSkins ? Optional.ofNullable(localSkinPath) : Optional.empty();
    }

    public static Optional<Path> getLocalCapePath() {
        return ModdyOptiConfig.get().customCapesAndSkins ? Optional.ofNullable(localCapePath) : Optional.empty();
    }

    private static Path resolvePath(String envValue, Path fallback) {
        if (envValue != null && !envValue.isBlank()) {
            Path p = Path.of(envValue);
            if (Files.isRegularFile(p)) {
                return p;
            }
        }
        return Files.isRegularFile(fallback) ? fallback : null;
    }
}
