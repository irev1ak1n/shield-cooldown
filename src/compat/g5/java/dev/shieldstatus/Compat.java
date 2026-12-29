package dev.shieldstatus;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Calls whose shape differs between Minecraft versions. This is the 26.x flavour. */
final class Compat {
    private Compat() {
    }

    static KeyMapping registerConfigKey() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("shieldstatus", "main"));
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.shieldstatus.config", 75, cat));
    }

    static void registerHud(HudCallback cb) {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("shieldstatus", "hud"), (extractor, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }
            cb.render(new GfxImpl(extractor, mc.font), mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        });
    }

    static Screen currentScreen(Minecraft mc) {
        return mc.gui.screen();
    }

    static void setScreen(Minecraft mc, Screen s) {
        mc.gui.setScreen(s);
    }

    static Screen createConfigScreen(Screen parent) {
        return new ConfigScreenImpl(parent);
    }

    static void playReadySound(float volume) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4f, Math.max(0f, Math.min(1f, volume))));
    }

    static float cooldownProgress(Player p, ItemStack shield) {
        return p.getCooldowns().getCooldownPercent(shield, 0f);
    }

    static int selectedSlot(Player p) {
        return p.getInventory().getSelectedSlot();
    }

    static boolean offhandOnRight(Minecraft mc) {
        return mc.options.mainHand().get() == HumanoidArm.LEFT;
    }
}
