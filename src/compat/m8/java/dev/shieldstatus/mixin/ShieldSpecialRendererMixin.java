package dev.shieldstatus.mixin;

import dev.shieldstatus.ShieldTint;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ShieldSpecialRenderer.class)
public class ShieldSpecialRendererMixin {
    private static final String SUBMIT =
            "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";
    private static final String COLLECTOR = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel:";
    private static final String ORDERED = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel:";
    private static final String BY_RENDER_TYPE =
            "(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V";
    private static final String BY_SPRITE =
            "(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;"
                    + "Lnet/minecraft/client/resources/model/sprite/SpriteGetter;I)V";

    @ModifyArg(method = SUBMIT, at = @At(value = "INVOKE", target = COLLECTOR + BY_RENDER_TYPE), index = 6)
    private int shieldstatus$plain(int color) {
        return ShieldTint.argb(color);
    }

    @ModifyArg(method = SUBMIT, at = @At(value = "INVOKE", target = COLLECTOR + BY_SPRITE), index = 5)
    private int shieldstatus$sprite(int color) {
        return ShieldTint.argb(color);
    }

    @ModifyArg(method = SUBMIT, at = @At(value = "INVOKE", target = ORDERED + BY_RENDER_TYPE), index = 6)
    private int shieldstatus$ordered(int color) {
        return ShieldTint.argb(color);
    }
}
