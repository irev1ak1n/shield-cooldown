package dev.shieldstatus.mixin;

import dev.shieldstatus.ShieldStatusMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    /** Entity event 30 is what the server sends when a player's shield gets disabled. */
    @Inject(method = "handleEntityEvent", at = @At("HEAD"))
    private void shieldstatus$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (packet.getEventId() != 30) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity e = packet.getEntity(mc.level);
        if (e instanceof Player p) {
            ShieldStatusMod.onShieldDisabled(p);
        }
    }
}
