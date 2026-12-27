package com.moddycraft.moddyopti.compat;

import org.spongepowered.asm.service.MixinService;

/**
 * Loader-agnostic compatibility detector for Sodium, Embeddium, and Iris.
 * Uses MixinService bytecode lookup so it is safe to call during early Mixin initialization
 * without prematurely loading mod classes.
 */
public final class ModdyOptiCompat {
    private static volatile Boolean sodiumLoaded;
    private static volatile Boolean irisLoaded;

    private ModdyOptiCompat() {
    }

    public static boolean isSodiumLoaded() {
        Boolean cached = sodiumLoaded;
        if (cached != null) {
            return cached;
        }
        boolean found = hasClass("net.caffeinemc.mods.sodium.client.SodiumClientMod")
                || hasClass("me.jellysquid.mods.sodium.client.SodiumClientMod")
                || hasClass("org.embeddedt.embeddium.impl.Embeddium");
        sodiumLoaded = found;
        return found;
    }

    public static boolean isIrisLoaded() {
        Boolean cached = irisLoaded;
        if (cached != null) {
            return cached;
        }
        boolean found = hasClass("net.irisshaders.iris.Iris")
                || hasClass("net.coderbot.iris.Iris");
        irisLoaded = found;
        return found;
    }

    private static boolean hasClass(String className) {
        try {
            if (MixinService.getService().getBytecodeProvider().getClassNode(className, false) != null) {
                return true;
            }
        } catch (Throwable ignored) {
            // Fall back to resource lookup
        }
        String resourcePath = className.replace('.', '/') + ".class";
        ClassLoader cl = ModdyOptiCompat.class.getClassLoader();
        return cl != null && cl.getResource(resourcePath) != null;
    }
}
