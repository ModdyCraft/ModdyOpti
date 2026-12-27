package com.moddycraft.moddyopti.profile;

/**
 * Built-in ModdyLauncher / ModdyOpti performance & playstyle presets.
 */
public enum ProfilePreset {
    MAX_FPS("Max FPS"),
    BALANCED("Balanced"),
    QUALITY("Quality"),
    PVP("PvP"),
    SURVIVAL("Survival"),
    SHADERS("Shaders"),
    CUSTOM("Custom");

    private final String displayName;

    ProfilePreset(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public ProfilePreset nextPrimary() {
        return switch (this) {
            case MAX_FPS -> BALANCED;
            case BALANCED -> QUALITY;
            case QUALITY -> PVP;
            case PVP -> SURVIVAL;
            case SURVIVAL -> SHADERS;
            case SHADERS -> CUSTOM;
            case CUSTOM -> MAX_FPS;
        };
    }
}
