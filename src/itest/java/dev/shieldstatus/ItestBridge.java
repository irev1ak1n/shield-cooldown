package dev.shieldstatus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Lives in the mod's package so the test driver can reach the package-private version adapter. */
public final class ItestBridge {
    private ItestBridge() {
    }

    public static void openConfig(Minecraft mc) {
        Compat.setScreen(mc, Compat.createConfigScreen(Compat.currentScreen(mc)));
    }

    public static void closeScreen(Minecraft mc) {
        Screen s = Compat.currentScreen(mc);
        if (s != null) {
            s.onClose();
        }
    }
}
