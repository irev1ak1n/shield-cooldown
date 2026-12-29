package dev.shieldstatus.mixin;

import dev.shieldstatus.ShieldTint;
import dev.shieldstatus.TintHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @Inject(method = "appendItemLayers", at = @At("HEAD"))
    private void shieldstatus$remember(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context,
                                       Level level, LivingEntity owner, int seed, CallbackInfo ci) {
        boolean local = ShieldTint.isLocalShield(stack);
        ((TintHolder) (Object) state).shieldstatus$setStack(local ? stack : ItemStack.EMPTY);
        if (local) {
            state.setAnimated();
        }
    }
}
