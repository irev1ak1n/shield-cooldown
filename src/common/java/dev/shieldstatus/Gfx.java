package dev.shieldstatus;

import net.minecraft.world.item.ItemStack;

/** The few drawing operations the HUD needs; each Minecraft version group implements them. */
public interface Gfx {
    void fill(int x1, int y1, int x2, int y2, int argb);

    void text(String s, int x, int y, int argb);

    int textWidth(String s);

    void item(ItemStack stack, int x, int y);

    void push();

    void translate(float x, float y);

    void scale(float s);

    void pop();
}
