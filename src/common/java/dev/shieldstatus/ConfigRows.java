package dev.shieldstatus;

import dev.shieldstatus.core.ShieldConfig;
import java.util.ArrayList;
import java.util.List;

/** The settings list shown in the config screen, independent of the screen API of each version. */
public final class ConfigRows {
    public static final int[] PALETTE = {
        0x55FF55, 0xFFDD33, 0xFF4444, 0xFF9933, 0x55FFFF, 0x5599FF, 0xFF55FF, 0xFFFFFF, 0xAAAAAA
    };
    private static final String[] STYLES = {"Minimal", "Progress bar", "Shield icon"};

    public interface IntGet { int get(); }

    public interface IntSet { void set(int v); }

    public static final class Row {
        public final String label;
        public final java.util.function.Supplier<String> value;
        /** Moves the value by dir (+1 / -1). */
        public final java.util.function.IntConsumer step;
        public final boolean stepper;

        Row(String label, java.util.function.Supplier<String> value, java.util.function.IntConsumer step, boolean stepper) {
            this.label = label;
            this.value = value;
            this.step = step;
            this.stepper = stepper;
        }
    }

    private ConfigRows() {
    }

    public static List<Row> build(ShieldConfig c) {
        List<Row> r = new ArrayList<>();
        r.add(toggle("HUD", () -> c.enabled, v -> c.enabled = v));
        r.add(new Row("Style", () -> STYLES[c.style], d -> c.style = Math.floorMod(c.style + d, STYLES.length), false));
        r.add(toggle("Crosshair indicator", () -> c.crosshairIndicator, v -> c.crosshairIndicator = v));
        r.add(toggle("Slot highlight", () -> c.slotHighlight, v -> c.slotHighlight = v));
        r.add(toggle("Cooldown numbers", () -> c.cooldownNumbers, v -> c.cooldownNumbers = v));
        r.add(toggle("Progress bar", () -> c.progressBar, v -> c.progressBar = v));
        r.add(toggle("Shield icon", () -> c.shieldIcon, v -> c.shieldIcon = v));
        r.add(toggle("Durability", () -> c.durability, v -> c.durability = v));
        r.add(toggle("Durability as %", () -> c.durabilityPercent, v -> c.durabilityPercent = v));
        r.add(toggle("Durability when ready", () -> c.durabilityWhenReady, v -> c.durabilityWhenReady = v));
        r.add(number("Low durability %", 1, 90, 5, () -> c.lowDurabilityPercent, v -> c.lowDurabilityPercent = v, "%"));
        r.add(toggle("Opponent tracking", () -> c.opponentTracking, v -> c.opponentTracking = v));
        r.add(number("Opponent estimate", 1, 15, 1, () -> c.opponentSeconds, v -> c.opponentSeconds = v, "s"));
        r.add(toggle("Sound when ready", () -> c.soundNotification, v -> c.soundNotification = v));
        r.add(number("Sound volume", 0, 100, 10, () -> c.soundVolumePercent, v -> c.soundVolumePercent = v, "%"));
        r.add(toggle("Hide when ready", () -> c.hideWhenReady, v -> c.hideWhenReady = v));
        r.add(toggle("Hide with no shield", () -> c.hideWhenNoShield, v -> c.hideWhenNoShield = v));
        r.add(color("Ready color", () -> c.readyColor, v -> c.readyColor = v));
        r.add(color("Blocking color", () -> c.blockingColor, v -> c.blockingColor = v));
        r.add(color("Disabled color", () -> c.disabledColor, v -> c.disabledColor = v));
        r.add(color("Opponent color", () -> c.opponentColor, v -> c.opponentColor = v));
        r.add(color("Low durability color", () -> c.lowDurabilityColor, v -> c.lowDurabilityColor = v));
        r.add(number("Offset X", -ShieldConfig.OFFSET_LIMIT, ShieldConfig.OFFSET_LIMIT, 2, () -> c.offsetX, v -> c.offsetX = v, ""));
        r.add(number("Offset Y", -ShieldConfig.OFFSET_LIMIT, ShieldConfig.OFFSET_LIMIT, 2, () -> c.offsetY, v -> c.offsetY = v, ""));
        r.add(number("Scale", 50, 300, 10, () -> c.scalePercent, v -> c.scalePercent = v, "%"));
        r.add(number("Opacity", 10, 100, 10, () -> c.opacityPercent, v -> c.opacityPercent = v, "%"));
        return r;
    }

    private static Row toggle(String label, java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
        return new Row(label, () -> get.getAsBoolean() ? "ON" : "OFF", d -> set.accept(!get.getAsBoolean()), false);
    }

    private static Row number(String label, int min, int max, int step, IntGet get, IntSet set, String suffix) {
        return new Row(label, () -> get.get() + suffix, d -> set.set(ShieldConfig.clamp(get.get() + d * step, min, max)), true);
    }

    private static Row color(String label, IntGet get, IntSet set) {
        return new Row(label, () -> "#" + ShieldConfig.hex(get.get()), d -> {
            int idx = -1;
            for (int i = 0; i < PALETTE.length; i++) {
                if (PALETTE[i] == get.get()) {
                    idx = i;
                }
            }
            set.set(PALETTE[Math.floorMod(idx + d, PALETTE.length)]);
        }, false);
    }
}
