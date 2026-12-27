package com.moddycraft.moddyopti.compat;

import org.spongepowered.asm.service.MixinService;

/**
 * Early loader-agnostic compatibility detector for Sodium, Embeddium, and Iris.
 */
public final class CompatDetector {
    private static volatile Boolean sodiumLoaded;
    private static volatile Boolean irisLoaded;

    private CompatDetector() {
    }

    public static boolean isSodiumLoaded() {
        Boolean cached = sodiumLoaded;
        if (cached != null) return cached;
        boolean found = hasClass("net.caffeinemc.mods.sodium.client.SodiumClientMod")
                || hasClass("me.jellysquid.mods.sodium.client.SodiumClientMod")
                || hasClass("org.embeddedt.embeddium.impl.Embeddium");
        sodiumLoaded = found;
        return found;
    }

    public static boolean isIrisLoaded() {
        Boolean cached = irisLoaded;
        if (cached != null) return cached;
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
        }
        ClassLoader cl = CompatDetector.class.getClassLoader();
        return cl != null && cl.getResource(className.replace('.', '/') + ".class") != null;
    }
}
