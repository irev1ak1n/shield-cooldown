package dev.shieldstatus.mixin;

import dev.shieldstatus.ShieldTint;
import dev.shieldstatus.TintHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateMixin implements TintHolder {
    @Unique
    private ItemStack shieldstatus$stack = ItemStack.EMPTY;

    @Override
    public void shieldstatus$setStack(ItemStack stack) {
        this.shieldstatus$stack = stack;
    }

    @Override
    public ItemStack shieldstatus$getStack() {
        return this.shieldstatus$stack;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void shieldstatus$begin(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        ShieldTint.begin(this.shieldstatus$stack);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void shieldstatus$end(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        ShieldTint.end();
    }
}
