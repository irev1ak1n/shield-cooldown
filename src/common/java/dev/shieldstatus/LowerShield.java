package dev.shieldstatus;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Keeps the first-person shield low: heights come from the settings. */
public final class LowerShield {
    private static final float EASE = 0.3f;
    private static final float[] drop = new float[2];

    private LowerShield() {
    }

    public static void apply(PoseStack poseStack, InteractionHand hand, ItemStack stack) {
        if (stack == null || !stack.is(Items.SHIELD)) {
            return;
        }
        int i = hand == InteractionHand.MAIN_HAND ? 0 : 1;
        if (!ShieldConfig.lowerEnabled) {
            drop[i] = 0f;
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean raised = player.isUsingItem() && player.getUsedItemHand() == hand;
        drop[i] += ((float) (raised ? ShieldConfig.blockDrop : ShieldConfig.holdDrop) - drop[i]) * EASE;
        poseStack.translate(0f, -drop[i], 0f);
    }
}
