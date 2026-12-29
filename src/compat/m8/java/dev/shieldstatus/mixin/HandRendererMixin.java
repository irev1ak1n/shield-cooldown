package dev.shieldstatus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.shieldstatus.LowerShield;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HandRendererMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void shieldstatus$lower(PlayerRenderState player, FirstPersonHandsAndItemsRenderState state,
                                    float partialTick, float pitch, InteractionHand hand, float swing,
                                    ItemStack stack, float equip, PoseStack poseStack,
                                    SubmitNodeCollector collector, int light, CallbackInfo ci) {
        LowerShield.apply(poseStack, hand, stack);
    }
}
