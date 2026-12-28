package dev.shieldstatus;

import dev.shieldstatus.core.HudVisibility;
import dev.shieldstatus.core.ShieldConfig;
import dev.shieldstatus.core.ShieldStatus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HudRenderer {
    private static final ItemStack ICON = new ItemStack(Items.SHIELD);

    private HudRenderer() {
    }

    public static void render(Gfx g, int width, int height, ShieldConfig c, HudModel m) {
        if (!c.enabled) {
            return;
        }
        int alpha = Math.max(26, c.opacityPercent * 255 / 100);
        ShieldStatus s = m.status;
        int cx = width / 2;
        int cy = height / 2;

        if (HudVisibility.showCrosshair(c, s)) {
            drawCrosshair(g, cx, cy, argb(alpha, c.colorFor(s)));
        }
        if (c.slotHighlight && HudVisibility.showPanel(c, s)) {
            drawSlot(g, width, height, m, argb(alpha, c.colorFor(s)));
        }

        boolean panel = HudVisibility.showPanel(c, s);
        boolean dur = HudVisibility.showDurability(c, s) && !m.durabilityText.isEmpty();
        boolean opp = HudVisibility.showOpponents(c) && m.opponentCount > 0;
        if (!panel && !dur && !opp) {
            return;
        }

        g.push();
        g.translate(cx + c.offsetX, cy + c.offsetY);
        g.scale(c.scalePercent / 100f);
        int y = 0;
        if (panel) {
            y = drawPanel(g, c, m, s, alpha);
        }
        if (dur) {
            int col = m.durabilityLow ? c.lowDurabilityColor : 0xFFFFFF;
            String t = m.durabilityLow ? m.durabilityText + " !" : m.durabilityText;
            g.text(t, 0, y, argb(alpha, col));
            y += 10;
        }
        if (opp) {
            int col = argb(alpha, c.opponentColor);
            for (int i = 0; i < m.opponentCount; i++) {
                g.text(m.opponentText[i], 0, y, col);
                y += 10;
            }
        }
        g.pop();
    }

    private static int drawPanel(Gfx g, ShieldConfig c, HudModel m, ShieldStatus s, int alpha) {
        int color = argb(alpha, c.colorFor(s));
        boolean disabled = s == ShieldStatus.DISABLED;
        String num = disabled && c.cooldownNumbers ? m.countdown : "";
        switch (c.style) {
            case ShieldConfig.STYLE_MINIMAL -> {
                g.fill(0, 1, 6, 7, color);
                if (!num.isEmpty()) {
                    g.text(num, 9, 0, color);
                }
                return 10;
            }
            case ShieldConfig.STYLE_BAR -> {
                if (c.progressBar) {
                    int w = 40;
                    float f = disabled ? m.fraction : 1f;
                    g.fill(-1, -1, w + 1, 5, argb(alpha, 0x000000));
                    g.fill(0, 0, w, 4, argb(alpha / 3, 0x808080));
                    g.fill(0, 0, Math.max(1, Math.round(w * f)), 4, color);
                    if (!num.isEmpty()) {
                        g.text(num, w + 4, -2, color);
                    }
                    return 8;
                }
                if (!num.isEmpty()) {
                    g.text(num, 0, 0, color);
                }
                g.fill(0, 9, 14, 10, color);
                return 12;
            }
            default -> {
                if (c.shieldIcon) {
                    g.fill(-1, -1, 17, 17, argb(alpha / 2, c.colorFor(s)));
                    g.item(ICON, 0, 0);
                    g.fill(-1, 17, 17, 19, color);
                    if (!num.isEmpty()) {
                        g.text(num, 21, 4, color);
                    }
                    return 22;
                }
                if (!num.isEmpty()) {
                    g.text(num, 0, 0, color);
                }
                g.fill(0, 9, 14, 10, color);
                return 12;
            }
        }
    }

    private static void drawCrosshair(Gfx g, int cx, int cy, int color) {
        int r = 7;
        int len = 3;
        g.fill(cx - r, cy - r, cx - r + len, cy - r + 1, color);
        g.fill(cx - r, cy - r, cx - r + 1, cy - r + len, color);
        g.fill(cx + r - len + 1, cy - r, cx + r + 1, cy - r + 1, color);
        g.fill(cx + r, cy - r, cx + r + 1, cy - r + len, color);
        g.fill(cx - r, cy + r, cx - r + len, cy + r + 1, color);
        g.fill(cx - r, cy + r - len + 1, cx - r + 1, cy + r + 1, color);
        g.fill(cx + r - len + 1, cy + r, cx + r + 1, cy + r + 1, color);
        g.fill(cx + r, cy + r - len + 1, cx + r + 1, cy + r + 1, color);
    }

    private static void drawSlot(Gfx g, int width, int height, HudModel m, int color) {
        int x;
        if (m.offhand) {
            x = width / 2 + (m.offhandOnRight ? 91 : -91 - 29) + 3;
        } else {
            x = width / 2 - 91 + m.hotbarSlot * 20 + 3;
        }
        int y = height - 22 + 3;
        int x2 = x + 16 + 0;
        g.fill(x - 3, y - 3, x2 + 3, y - 2, color);
        g.fill(x - 3, y + 17, x2 + 3, y + 18, color);
        g.fill(x - 3, y - 2, x - 2, y + 17, color);
        g.fill(x2 + 2, y - 2, x2 + 3, y + 17, color);
    }

    private static int argb(int alpha, int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }
}
