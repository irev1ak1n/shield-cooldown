package dev.shieldstatus;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class Compat {
    private Compat() {
    }

    static boolean onCooldown(Player player, ItemStack shield) {
        return player.getCooldowns().getCooldownPercent(shield.getItem(), 0f) > 0f;
    }
}
