package com.terraformersmc.modmenu.api;

/** Compile-only stand-in for Mod Menu's API. It is left out of the jar. */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> null;
    }
}
