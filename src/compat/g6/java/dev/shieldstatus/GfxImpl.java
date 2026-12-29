package dev.shieldstatus;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

final class GfxImpl implements Gfx {
    private final GuiGraphics g;
    private final Font font;

    GfxImpl(GuiGraphics g, Font font) {
        this.g = g;
        this.font = font;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        g.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String s, int x, int y, int argb) {
        g.drawString(font, s, x, y, argb, true);
    }

    @Override
    public int textWidth(String s) {
        return font.width(s);
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        g.renderItem(stack, x, y);
    }

    @Override
    public void push() {
        g.pose().pushMatrix();
    }

    @Override
    public void translate(float x, float y) {
        g.pose().translate(x, y);
    }

    @Override
    public void scale(float s) {
        g.pose().scale(s, s);
    }

    @Override
    public void pop() {
        g.pose().popMatrix();
    }
}
