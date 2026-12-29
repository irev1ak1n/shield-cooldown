package dev.shieldstatus;

import net.minecraft.world.item.ItemStack;

/** Lets the item render state remember which stack it was built from. */
public interface TintHolder {
    void shieldstatus$setStack(ItemStack stack);

    ItemStack shieldstatus$getStack();
}
