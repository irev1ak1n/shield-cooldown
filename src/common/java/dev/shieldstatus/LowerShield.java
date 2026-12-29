package dev.shieldstatus;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Moves the first-person shield down while it is not being raised. */
public final class LowerShield {
    private static final float DROP = 0.3f;
    private static final float EASE = 0.3f;
    private static final float[] drop = new float[2];

    private LowerShield() {
    }

    public static void apply(PoseStack poseStack, InteractionHand hand, ItemStack stack) {
        if (stack == null || !stack.is(Items.SHIELD)) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean raised = player.isUsingItem() && player.getUsedItemHand() == hand;
        int i = hand == InteractionHand.MAIN_HAND ? 0 : 1;
        drop[i] += ((raised ? 0f : DROP) - drop[i]) * EASE;
        poseStack.translate(0f, -drop[i], 0f);
    }
}
