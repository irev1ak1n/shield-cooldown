package dev.shieldstatus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class ConfigScreen extends ConfigScreenBase {
    public ConfigScreen(Screen parent) {
        super(parent);
    }

    public static void openFromGame(Minecraft client) {
        if (client.gui.screen() == null) {
            client.gui.setScreen(new ConfigScreen(null));
        }
    }

    @Override
    protected void show(Screen next) {
        if (minecraft != null) {
            minecraft.gui.setScreen(next);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        paint(new Painter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                graphics.fill(x1, y1, x2, y2, argb);
            }

            @Override
            public void text(net.minecraft.network.chat.Component text, int x, int y, int argb) {
                graphics.text(font, text, x, y, argb);
            }
        });
    }
}
