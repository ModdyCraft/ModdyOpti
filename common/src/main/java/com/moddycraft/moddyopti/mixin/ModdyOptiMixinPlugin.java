package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.compat.ModdyOptiCompat;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixin config plugin ensuring seamless compatibility with Sodium, Embeddium, and Iris.
 * Automatically disables vanilla-only chunk dispatcher mixins when Sodium is present.
 */
public final class ModdyOptiMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("ModdyOpti/Compat");

    @Override
    public void onLoad(String mixinPackage) {
        if (ModdyOptiCompat.isSodiumLoaded()) {
            LOGGER.info("[ModdyOpti] Sodium/Embeddium detected — enabling Sodium compatibility mode.");
        }
        if (ModdyOptiCompat.isIrisLoaded()) {
            LOGGER.info("[ModdyOpti] Iris detected — deferring shader pipeline to Iris.");
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean sodium = ModdyOptiCompat.isSodiumLoaded();
        if (sodium) {
            // Sodium replaces vanilla SectionRenderDispatcher, ModelBlockRenderer & VideoSettingsScreen
            if (mixinClassName.endsWith(".SectionRenderDispatcherMixin")
                    || mixinClassName.endsWith(".ModelBlockRendererMixin")) {
                LOGGER.info("[ModdyOpti] Skipping {} (managed by Sodium).", mixinClassName);
                return false;
            }
            if (mixinClassName.endsWith(".VideoSettingsScreenMixin")) {
                LOGGER.info("[ModdyOpti] Skipping VideoSettingsScreenMixin (using OptionsScreen button for Sodium).");
                return false;
            }
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
