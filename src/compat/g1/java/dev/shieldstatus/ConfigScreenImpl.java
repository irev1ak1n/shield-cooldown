package dev.shieldstatus;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ConfigScreenImpl extends Screen {
    private static final int PER_COLUMN = 4;
    private static final int PAGE_SIZE = PER_COLUMN * 2;

    private final Screen parent;
    private final List<ConfigRows.Row> rows = ConfigRows.build(ShieldStatusMod.config);
    private int page;

    ConfigScreenImpl(Screen parent) {
        super(Component.literal("ShieldStatus"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int pages = (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        page = Math.max(0, Math.min(page, pages - 1));
        int colW = 170;
        int left = width / 2 - colW - 4;
        int top = Math.max(24, height / 2 - 70);
        for (int i = 0; i < PAGE_SIZE; i++) {
            int idx = page * PAGE_SIZE + i;
            if (idx >= rows.size()) {
                break;
            }
            ConfigRows.Row row = rows.get(idx);
            int x = left + (i / PER_COLUMN) * (colW + 8);
            int y = top + (i % PER_COLUMN) * 24;
            if (row.stepper) {
                addRenderableWidget(Button.builder(Component.literal("-"), b -> change(row, -1)).bounds(x, y, 20, 20).build());
                addRenderableWidget(Button.builder(label(row), b -> change(row, 1)).bounds(x + 22, y, colW - 44, 20).build());
                addRenderableWidget(Button.builder(Component.literal("+"), b -> change(row, 1)).bounds(x + colW - 20, y, 20, 20).build());
            } else {
                addRenderableWidget(Button.builder(label(row), b -> change(row, 1)).bounds(x, y, colW, 20).build());
            }
        }
        int fy = top + PER_COLUMN * 24 + 6;
        int cx = width / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(cx - 130, fy, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(cx + 100, fy, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), b -> {
            ShieldStatusMod.config.resetToDefaults();
            rebuildWidgets();
        }).bounds(cx - 96, fy, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx + 2, fy, 96, 20).build());
    }

    private Component label(ConfigRows.Row row) {
        return Component.literal(row.label + ": " + row.value.get());
    }

    private void change(ConfigRows.Row row, int dir) {
        row.step.accept(dir);
        ShieldStatusMod.config.validate();
        rebuildWidgets();
    }

    private void turn(int dir) {
        int pages = (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        page = Math.floorMod(page + dir, pages);
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int pages = (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        g.drawCenteredString(font, "ShieldStatus  (" + (page + 1) + "/" + pages + ")", width / 2, Math.max(8, height / 2 - 70 - 16), 0xFFFFFF);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(GuiGraphics g) {
        // keep the world visible so changes can be previewed on the live HUD
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        ConfigStore.save(ShieldStatusMod.config);
        minecraft.setScreen(parent);
    }
}
