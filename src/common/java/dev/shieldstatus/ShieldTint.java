package dev.shieldstatus;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Decides the tint for the local player's shield and hands it to the render hooks.
 * Render hooks call begin() before a shield is drawn and end() after it.
 */
public final class ShieldTint {
    // Per-channel multipliers applied on top of the vanilla shield texture.
    private static final float[] GREEN = {0.25f, 1.0f, 0.25f};
    private static final float[] YELLOW = {1.0f, 0.9f, 0.1f};
    private static final float[] RED = {1.0f, 0.15f, 0.15f};

    private static float[] current;

    private ShieldTint() {
    }

    /** True for a shield that sits in the local player's inventory, hands included. */
    public static boolean isLocalShield(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.SHIELD)) {
            return false;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            if (player.getInventory().getItem(i) == stack) {
                return true;
            }
        }
        return false;
    }

    public static void begin(ItemStack stack) {
        current = isLocalShield(stack) ? colorFor(stack) : null;
    }

    public static void end() {
        current = null;
    }

    private static float[] colorFor(ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        if (Compat.onCooldown(player, stack)) {
            return RED;
        }
        boolean raising = player.isUsingItem() && player.getUseItem() == stack && !player.isBlocking();
        return raising ? YELLOW : GREEN;
    }

    public static float red(float value) {
        return current == null ? value : value * current[0];
    }

    public static float green(float value) {
        return current == null ? value : value * current[1];
    }

    public static float blue(float value) {
        return current == null ? value : value * current[2];
    }

    /** Applies the tint to a packed ARGB color. Returns it unchanged when no shield is being drawn. */
    public static int argb(int color) {
        if (current == null) {
            return color;
        }
        int a = color >>> 24;
        int r = Math.round(((color >> 16) & 0xFF) * current[0]);
        int g = Math.round(((color >> 8) & 0xFF) * current[1]);
        int b = Math.round((color & 0xFF) * current[2]);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
