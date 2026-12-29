package dev.shieldstatus;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

final class KeyBinds {
    private KeyBinds() {
    }

    static KeyMapping register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("shieldstatus", "main"));
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.shieldstatus.open", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
    }
}
