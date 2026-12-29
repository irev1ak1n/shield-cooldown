package dev.shieldstatus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.shieldstatus.ShieldTint;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityWithoutLevelRenderer.class)
public class BewlrMixin {
    @Inject(method = "renderByItem", at = @At("HEAD"))
    private void shieldstatus$begin(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                                    MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        ShieldTint.begin(stack);
    }

    @Inject(method = "renderByItem", at = @At("RETURN"))
    private void shieldstatus$end(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                                  MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        ShieldTint.end();
    }
}
