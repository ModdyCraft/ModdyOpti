package com.moddycraft.moddyopti.utilities;

import com.moddycraft.moddyopti.profile.ModdyProfile;
import com.moddycraft.moddyopti.profile.ProfileManager;
import com.moddycraft.moddyopti.shaders.ShaderBridge;
import com.moddycraft.moddyopti.ui.ModdySettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Configurable keybinds for Zoom (C), ModdyOpti Menu (O), and Shader Reload (R),
 * synced directly with config/moddyopti-profile.json and supporting instant UI quick-rebind.
 */
public final class ModdyKeybinds {
    public static KeyMapping ZOOM_KEY;
    public static KeyMapping MENU_KEY;
    public static KeyMapping RELOAD_SHADERS_KEY;

    private static boolean initialized = false;
    private static boolean prevMenuDown = false;
    private static boolean prevReloadDown = false;

    private ModdyKeybinds() {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        ModdyProfile.KeybindSettings kb = ProfileManager.get().keybinds;
        ZOOM_KEY = new KeyMapping("key.moddyopti.zoom", kb.zoomKey, KeyMapping.Category.MISC);
        MENU_KEY = new KeyMapping("key.moddyopti.open_menu", kb.menuKey, KeyMapping.Category.MISC);
        RELOAD_SHADERS_KEY = new KeyMapping("key.moddyopti.reload_shaders", kb.reloadShadersKey, KeyMapping.Category.MISC);
    }

    public static void rebindZoom(int glfwKey) {
        ProfileManager.get().keybinds.zoomKey = glfwKey;
        if (ZOOM_KEY != null) ZOOM_KEY.setKey(InputConstants.Type.KEYSYM.getOrCreate(glfwKey));
        ProfileManager.save();
    }

    public static void rebindMenu(int glfwKey) {
        ProfileManager.get().keybinds.menuKey = glfwKey;
        if (MENU_KEY != null) MENU_KEY.setKey(InputConstants.Type.KEYSYM.getOrCreate(glfwKey));
        ProfileManager.save();
    }

    public static void rebindReloadShaders(int glfwKey) {
        ProfileManager.get().keybinds.reloadShadersKey = glfwKey;
        if (RELOAD_SHADERS_KEY != null) RELOAD_SHADERS_KEY.setKey(InputConstants.Type.KEYSYM.getOrCreate(glfwKey));
        ProfileManager.save();
    }

    public static String keyName(int glfwKey) {
        String name = GLFW.glfwGetKeyName(glfwKey, 0);
        if (name != null && !name.isBlank()) {
            return name.toUpperCase();
        }
        return "KEY_" + glfwKey;
    }

    public static void onClientTick(Minecraft mc) {
        if (!initialized || mc == null || mc.getWindow() == null) return;
        long handle = mc.getWindow().handle();
        ModdyProfile.KeybindSettings kb = ProfileManager.get().keybinds;

        boolean inWorld = mc.screen == null;
        boolean zoomHeld = inWorld && (isKeyDown(handle, kb.zoomKey) || ZOOM_KEY.isDown());
        ZoomEngine.tick(zoomHeld);

        boolean menuDown = inWorld && (isKeyDown(handle, kb.menuKey) || MENU_KEY.consumeClick());
        if (menuDown && !prevMenuDown) {
            mc.setScreen(new ModdySettingsScreen(null));
        }
        prevMenuDown = menuDown;

        boolean reloadDown = inWorld && (isKeyDown(handle, kb.reloadShadersKey) || RELOAD_SHADERS_KEY.consumeClick());
        if (reloadDown && !prevReloadDown) {
            ShaderBridge.getInstance().reload(mc);
        }
        prevReloadDown = reloadDown;
    }

    private static boolean isKeyDown(long window, int glfwKey) {
        return glfwKey > 0 && GLFW.glfwGetKey(window, glfwKey) == GLFW.GLFW_PRESS;
    }
}
