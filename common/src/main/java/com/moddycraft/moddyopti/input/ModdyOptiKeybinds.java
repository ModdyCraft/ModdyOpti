package com.moddycraft.moddyopti.input;

import com.moddycraft.moddyopti.ModdyOpti;
import com.moddycraft.moddyopti.shader.ShaderPackManager;
import com.moddycraft.moddyopti.ui.ModdyOptiScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Keybindings for ModdyOpti (Zoom, Shader Hot-Reload, Settings Menu).
 * Registered without requiring Fabric API so the mod stays standalone.
 */
public final class ModdyOptiKeybinds {
    public static KeyMapping.Category CATEGORY;
    public static KeyMapping ZOOM_KEY;
    public static KeyMapping RELOAD_SHADERS_KEY;
    public static KeyMapping OPEN_MENU_KEY;

    private static boolean initialized = false;

    private ModdyOptiKeybinds() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CATEGORY = KeyMapping.Category.MISC;
        ZOOM_KEY = new KeyMapping("key.moddyopti.zoom", GLFW.GLFW_KEY_C, CATEGORY);
        RELOAD_SHADERS_KEY = new KeyMapping("key.moddyopti.reload_shaders", GLFW.GLFW_KEY_R, CATEGORY);
        OPEN_MENU_KEY = new KeyMapping("key.moddyopti.open_menu", GLFW.GLFW_KEY_O, CATEGORY);
    }

    /**
     * Polled each client tick to handle hot-reload and settings menu shortcuts.
     */
    public static void onClientTick(Minecraft mc) {
        if (!initialized || mc == null) {
            return;
        }
        ZoomController.tick(ZOOM_KEY.isDown());

        while (RELOAD_SHADERS_KEY.consumeClick()) {
            ModdyOpti.LOGGER.info("[ModdyOpti] Hot-reloading shaderpacks via keybind...");
            ShaderPackManager.getInstance().reloadActiveShader(mc);
        }

        while (OPEN_MENU_KEY.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new ModdyOptiScreen(null));
            }
        }
    }
}
