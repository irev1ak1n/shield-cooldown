package dev.shieldstatus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

import net.minecraft.resources.ResourceLocation;

final class KeyBinds {
    private KeyBinds() {
    }

    static KeyMapping register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath("shieldstatus", "main"));
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shieldstatus.open", InputConstants.Type.KEYSYM, 75, category));
    }
}
