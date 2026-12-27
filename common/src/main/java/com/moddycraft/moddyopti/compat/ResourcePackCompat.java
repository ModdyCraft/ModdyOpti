package com.moddycraft.moddyopti.compat;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.moddycraft.moddyopti.ctm.ConnectedTexturesRegistry;
import com.moddycraft.moddyopti.optimization.DynamicLightsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Map;
import java.util.Optional;

/**
 * Ensures seamless compatibility with custom Resource Packs / Texture Packs:
 * - Detects custom GUI button sprites and title logos from active resource packs.
 * - Detects OptiFine-format CTM definitions (optifine/ctm/*.properties).
 * - Refreshes ModdyOpti caches automatically whenever resource packs are reloaded.
 */
public final class ResourcePackCompat {
    private static final Identifier VANILLA_BUTTON_SPRITE = Identifier.withDefaultNamespace("textures/gui/sprites/widget/button.png");
    private static final Identifier VANILLA_TITLE_LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");

    private static volatile boolean packOverridesButtons = false;
    private static volatile boolean packOverridesLogo = false;
    private static volatile int detectedCtmProperties = 0;

    private ResourcePackCompat() {
    }

    public static void onResourcesReloaded(Minecraft mc) {
        if (mc == null) {
            return;
        }
        ResourceManager rm = mc.getResourceManager();
        if (rm == null) {
            return;
        }

        packOverridesButtons = isOverriddenByCustomPack(rm, VANILLA_BUTTON_SPRITE);
        packOverridesLogo = isOverriddenByCustomPack(rm, VANILLA_TITLE_LOGO);

        // Discover OptiFine-style CTM properties in active resource packs
        try {
            Map<Identifier, Resource> ctmFiles = rm.listResources("optifine/ctm",
                    id -> id.getPath().endsWith(".properties"));
            detectedCtmProperties = ctmFiles.size();
        } catch (Throwable t) {
            detectedCtmProperties = 0;
        }

        ConnectedTexturesRegistry.onResourcePackReload(detectedCtmProperties);
        DynamicLightsManager.clear();

        ModdyOpti.LOGGER.info(
                "[ModdyOpti] Resource packs reloaded: customButtons={}, customLogo={}, optifineCtmFiles={}",
                packOverridesButtons, packOverridesLogo, detectedCtmProperties
        );
    }

    /**
     * Returns true if ModdyOpti should render its ModdyLauncher button style,
     * yielding automatically when a custom Texture Pack overrides button sprites.
     */
    public static boolean shouldApplyModdyButtons() {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.customBranding) {
            return false;
        }
        return !(cfg.respectResourcePackGui && packOverridesButtons);
    }

    /**
     * Returns true if ModdyOpti should render the orange M on the Minecraft title logo,
     * yielding automatically when a custom Texture Pack provides its own title logo.
     */
    public static boolean shouldApplyModdyLogo() {
        ModdyOptiConfig cfg = ModdyOptiConfig.get();
        if (!cfg.customBranding) {
            return false;
        }
        return !(cfg.respectResourcePackGui && packOverridesLogo);
    }

    public static int getDetectedCtmProperties() {
        return detectedCtmProperties;
    }

    private static boolean isOverriddenByCustomPack(ResourceManager rm, Identifier id) {
        try {
            Optional<Resource> res = rm.getResource(id);
            if (res.isEmpty()) {
                return false;
            }
            String sourceId = res.get().sourcePackId();
            return sourceId != null
                    && !sourceId.equals("vanilla")
                    && !sourceId.equals("mod_resources")
                    && !sourceId.equals("fabric");
        } catch (Throwable t) {
            return false;
        }
    }
}
