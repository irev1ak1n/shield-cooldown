package dev.shieldstatus;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/** Layout and logic of the settings screen. Drawing lives in the version-specific subclass. */
public abstract class ConfigScreenBase extends Screen {
    /** Draws text and boxes without exposing the version-specific graphics type. */
    protected interface Painter {
        void fill(int x1, int y1, int x2, int y2, int argb);

        void text(Component text, int x, int y, int argb);
    }

    private static final String[] STATE_NAMES = {"Enabled", "Disabled", "Blocking Delay"};
    private static final String[] STATE_TIPS = {
            "Shield is ready and can block (default green)",
            "Shield is disabled and on cooldown (default red)",
            "Shield is being raised but cannot block yet (default yellow)"
    };

    protected final Screen parent;
    private int page;
    private int state;
    private boolean syncing;
    private EditBox hexBox;
    private final ValueSlider[] channels = new ValueSlider[3];

    protected int swatchX;
    protected int swatchY;
    protected int swatchW;
    protected int swatchH;
    protected boolean showSwatch;
    protected boolean showTitle;
    protected int titleY = 8;

    protected ConfigScreenBase(Screen parent) {
        super(Component.literal("Shield Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        showSwatch = false;
        int w = Math.min(260, width - 16);
        int x0 = (width - w) / 2;
        boolean compact = height < 210;
        showTitle = !compact;
        int tabY = compact ? 4 : 22;
        int top = compact ? 28 : 48;
        int rows = page == 0 ? 3 : 6;
        int step = Math.max(20, Math.min(24, (height - 30 - top) / rows));

        int half = (w - 4) / 2;
        Button tabPosition = button("Shield Position", "Lower the first-person shield and set its heights",
                x0, tabY, half, () -> switchPage(0));
        Button tabColors = button("Shield Colors", "Choose the tint color for each shield state",
                x0 + half + 4, tabY, w - half - 4, () -> switchPage(1));
        tabPosition.active = page != 0;
        tabColors.active = page != 1;

        if (page == 0) {
            buildPosition(x0, top, step, w);
        } else {
            buildColors(x0, top, step, w);
        }

        int bottom = height - 26;
        button("Reset All to Defaults", "Restore every setting to its default value",
                x0, bottom, half, () -> {
                    ShieldConfig.resetAll();
                    rebuildWidgets();
                });
        button("Done", "Save and close", x0 + half + 4, bottom, w - half - 4, this::onClose);
    }

    private void switchPage(int next) {
        page = next;
        rebuildWidgets();
    }

    private void buildPosition(int x0, int top, int step, int w) {
        addToggle(x0, top, w, "Lower Shield", () -> ShieldConfig.lowerEnabled, ShieldConfig::setLowerEnabled,
                "Lowers the first-person shield. Off restores the vanilla position; your heights are kept");

        addSlider(new ValueSlider(x0, top + step, w, "Holding Height", 100, 0,
                ShieldConfig.holdDrop / ShieldConfig.MAX_HOLD * 100, ConfigScreenBase::percent,
                p -> ShieldConfig.setHold(p / 100 * ShieldConfig.MAX_HOLD)),
                "How far the shield is lowered while you are not blocking. 0% is the vanilla position, 100% is the lowest");
        addSlider(new ValueSlider(x0, top + step * 2, w, "Blocking Height", 100, 0,
                ShieldConfig.blockDrop / ShieldConfig.MAX_DROP * 100, ConfigScreenBase::percent,
                p -> ShieldConfig.setBlock(p / 100 * ShieldConfig.MAX_DROP)),
                "How far the shield is lowered while you are blocking. Independent of the holding height");
    }

    private static String percent(double v) {
        return Math.round(v) + "%";
    }

    private void buildColors(int x0, int top, int step, int w) {
        addToggle(x0, top, w, "Shield Coloring", () -> ShieldConfig.colorEnabled, ShieldConfig::setColorEnabled,
                "Tints the shield by state. Off restores vanilla colors; your colors are kept");

        int third = (w - 8) / 3;
        for (int i = 0; i < 3; i++) {
            final int index = i;
            Button b = button(STATE_NAMES[i], STATE_TIPS[i], x0 + i * (third + 4), top + step,
                    i == 2 ? w - 2 * (third + 4) : third, () -> {
                        state = index;
                        rebuildWidgets();
                    });
            b.active = state != i;
        }

        String[] names = {"Red", "Green", "Blue"};
        for (int c = 0; c < 3; c++) {
            final int channel = c;
            int shift = 16 - 8 * c;
            ValueSlider slider = new ValueSlider(x0, top + step * (2 + c), w, names[c], 255, 0,
                    (ShieldConfig.color(state) >> shift) & 0xFF, v -> String.format(Locale.ROOT, "%.0f", v),
                    v -> {
                        int mask = 0xFF << (16 - 8 * channel);
                        int next = (ShieldConfig.color(state) & ~mask) | ((int) v << (16 - 8 * channel));
                        ShieldConfig.setColor(state, next);
                        syncHex();
                    });
            channels[c] = slider;
            addSlider(slider, "0 to 255. Changing it updates the hex value");
        }

        int row = top + step * 5;
        hexBox = new EditBox(font, x0, row, 80, 20, Component.literal("Hex color"));
        hexBox.setMaxLength(7);
        hexBox.setValue(ShieldConfig.toHex(ShieldConfig.color(state)));
        hexBox.setTooltip(Tooltip.create(Component.literal("Hex color, for example #40FF40. Invalid input is ignored")));
        hexBox.setResponder(this::onHexChanged);
        addRenderableWidget(hexBox);

        swatchX = x0 + 88;
        swatchY = row;
        swatchW = 40;
        swatchH = 20;
        showSwatch = true;

        button("Reset", "Restore this state's default color", x0 + 136, row, w - 136, () -> {
            ShieldConfig.resetColor(state);
            rebuildWidgets();
        });
    }

    private void onHexChanged(String text) {
        if (syncing) {
            return;
        }
        int rgb = ShieldConfig.parseHex(text);
        hexBox.setTextColor(rgb < 0 ? 0xFFFF5555 : 0xFFE0E0E0);
        if (rgb < 0) {
            return;
        }
        ShieldConfig.setColor(state, rgb);
        syncing = true;
        for (int c = 0; c < 3; c++) {
            if (channels[c] != null) {
                channels[c].set((rgb >> (16 - 8 * c)) & 0xFF);
            }
        }
        syncing = false;
    }

    private void syncHex() {
        if (syncing || hexBox == null) {
            return;
        }
        syncing = true;
        hexBox.setValue(ShieldConfig.toHex(ShieldConfig.color(state)));
        hexBox.setTextColor(0xFFE0E0E0);
        syncing = false;
    }

    private void addToggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set, String tip) {
        final Button[] holder = new Button[1];
        holder[0] = button(onOff(name, get.getAsBoolean()), tip, x, y, w, () -> {
            set.accept(!get.getAsBoolean());
            holder[0].setMessage(Component.literal(onOff(name, get.getAsBoolean())));
        });
    }

    private static String onOff(String name, boolean on) {
        return name + ": " + (on ? "ON" : "OFF");
    }

    private Button button(String label, String tip, int x, int y, int w, Runnable action) {
        Button b = Button.builder(Component.literal(label), btn -> {
            if (action != null) {
                action.run();
            }
        }).bounds(x, y, w, 20).build();
        b.setTooltip(Tooltip.create(Component.literal(tip)));
        addRenderableWidget(b);
        return b;
    }

    private void addSlider(ValueSlider slider, String tip) {
        slider.setTooltip(Tooltip.create(Component.literal(tip)));
        addRenderableWidget(slider);
    }

    protected void paint(Painter p) {
        if (showTitle) {
            Component title = Component.literal("Shield Settings");
            p.text(title, (width - font.width(title)) / 2, titleY, 0xFFFFFFFF);
        }
        if (showSwatch) {
            p.fill(swatchX - 1, swatchY - 1, swatchX + swatchW + 1, swatchY + swatchH + 1, 0xFFFFFFFF);
            p.fill(swatchX, swatchY, swatchX + swatchW, swatchY + swatchH, 0xFF000000 | ShieldConfig.color(state));
        }
    }

    /** Opens a screen, or closes to the game when it is null. */
    protected abstract void show(Screen next);

    @Override
    public void onClose() {
        ShieldConfig.saveIfDirty();
        show(parent);
    }

    @Override
    public void removed() {
        ShieldConfig.saveIfDirty();
    }

    /** Slider with a name, a unit-aware value label and fixed decimal steps. */
    private static final class ValueSlider extends AbstractSliderButton {
        private final String name;
        private final double max;
        private final int decimals;
        private final DoubleFunction<String> format;
        private final DoubleConsumer onChange;

        ValueSlider(int x, int y, int w, String name, double max, int decimals, double initial,
                    DoubleFunction<String> format, DoubleConsumer onChange) {
            super(x, y, w, 20, Component.empty(), initial / max);
            this.name = name;
            this.max = max;
            this.decimals = decimals;
            this.format = format;
            this.onChange = onChange;
            updateMessage();
        }

        private double snapped() {
            double scale = decimals == 0 ? 1.0 : 100.0;
            return Math.round(value * max * scale) / scale;
        }

        void set(double v) {
            value = Math.max(0.0, Math.min(1.0, v / max));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (name == null) {
                return;
            }
            setMessage(Component.literal(name + ": " + format.apply(snapped())));
        }

        @Override
        protected void applyValue() {
            double v = snapped();
            value = Math.max(0.0, Math.min(1.0, v / max));
            onChange.accept(v);
        }
    }
}
