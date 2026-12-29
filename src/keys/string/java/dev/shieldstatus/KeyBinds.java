package dev.shieldstatus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

final class KeyBinds {
    private KeyBinds() {
    }

    static KeyMapping register() {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldstatus.open", InputConstants.Type.KEYSYM, InputConstants.KEY_K, "key.categories.shieldstatus"));
    }
}
