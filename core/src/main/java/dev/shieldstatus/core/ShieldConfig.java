package dev.shieldstatus.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Properties;

public final class ShieldConfig {
    public static final int STYLE_MINIMAL = 0;
    public static final int STYLE_BAR = 1;
    public static final int STYLE_ICON = 2;
    public static final int STYLE_COUNT = 3;

    public boolean enabled = true;
    public int style = STYLE_ICON;

    public boolean crosshairIndicator = true;
    public boolean slotHighlight = true;
    public boolean cooldownNumbers = true;
    public boolean progressBar = true;
    public boolean shieldIcon = true;
    public boolean durability = true;
    public boolean durabilityPercent = false;
    public boolean durabilityWhenReady = true;
    public boolean opponentTracking = true;
    public boolean soundNotification = false;

    public boolean hideWhenReady = false;
    public boolean hideWhenNoShield = true;

    public int readyColor = 0x55FF55;
    public int blockingColor = 0xFFDD33;
    public int disabledColor = 0xFF4444;
    public int opponentColor = 0xFF9933;
    public int lowDurabilityColor = 0xFF5555;

    public int offsetX = 14;
    public int offsetY = 10;
    public int scalePercent = 100;
    public int opacityPercent = 90;
    public int lowDurabilityPercent = 20;
    public int opponentSeconds = 5;
    public int soundVolumePercent = 50;

    public static final int OFFSET_LIMIT = 400;

    public void validate() {
        style = clamp(style, 0, STYLE_COUNT - 1);
        offsetX = clamp(offsetX, -OFFSET_LIMIT, OFFSET_LIMIT);
        offsetY = clamp(offsetY, -OFFSET_LIMIT, OFFSET_LIMIT);
        scalePercent = clamp(scalePercent, 50, 300);
        opacityPercent = clamp(opacityPercent, 10, 100);
        lowDurabilityPercent = clamp(lowDurabilityPercent, 1, 90);
        opponentSeconds = clamp(opponentSeconds, 1, 15);
        soundVolumePercent = clamp(soundVolumePercent, 0, 100);
        readyColor &= 0xFFFFFF;
        blockingColor &= 0xFFFFFF;
        disabledColor &= 0xFFFFFF;
        opponentColor &= 0xFFFFFF;
        lowDurabilityColor &= 0xFFFFFF;
    }

    public void resetToDefaults() {
        copyFrom(new ShieldConfig());
    }

    public void copyFrom(ShieldConfig o) {
        enabled = o.enabled;
        style = o.style;
        crosshairIndicator = o.crosshairIndicator;
        slotHighlight = o.slotHighlight;
        cooldownNumbers = o.cooldownNumbers;
        progressBar = o.progressBar;
        shieldIcon = o.shieldIcon;
        durability = o.durability;
        durabilityPercent = o.durabilityPercent;
        durabilityWhenReady = o.durabilityWhenReady;
        opponentTracking = o.opponentTracking;
        soundNotification = o.soundNotification;
        hideWhenReady = o.hideWhenReady;
        hideWhenNoShield = o.hideWhenNoShield;
        readyColor = o.readyColor;
        blockingColor = o.blockingColor;
        disabledColor = o.disabledColor;
        opponentColor = o.opponentColor;
        lowDurabilityColor = o.lowDurabilityColor;
        offsetX = o.offsetX;
        offsetY = o.offsetY;
        scalePercent = o.scalePercent;
        opacityPercent = o.opacityPercent;
        lowDurabilityPercent = o.lowDurabilityPercent;
        opponentSeconds = o.opponentSeconds;
        soundVolumePercent = o.soundVolumePercent;
    }

    public int colorFor(ShieldStatus s) {
        return switch (s) {
            case READY -> readyColor;
            case BLOCKING -> blockingColor;
            case DISABLED -> disabledColor;
            default -> 0x888888;
        };
    }

    public int opponentCooldownTicks() {
        return opponentSeconds * 20;
    }

    public void save(Writer w) throws IOException {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("style", Integer.toString(style));
        p.setProperty("crosshairIndicator", Boolean.toString(crosshairIndicator));
        p.setProperty("slotHighlight", Boolean.toString(slotHighlight));
        p.setProperty("cooldownNumbers", Boolean.toString(cooldownNumbers));
        p.setProperty("progressBar", Boolean.toString(progressBar));
        p.setProperty("shieldIcon", Boolean.toString(shieldIcon));
        p.setProperty("durability", Boolean.toString(durability));
        p.setProperty("durabilityPercent", Boolean.toString(durabilityPercent));
        p.setProperty("durabilityWhenReady", Boolean.toString(durabilityWhenReady));
        p.setProperty("opponentTracking", Boolean.toString(opponentTracking));
        p.setProperty("soundNotification", Boolean.toString(soundNotification));
        p.setProperty("hideWhenReady", Boolean.toString(hideWhenReady));
        p.setProperty("hideWhenNoShield", Boolean.toString(hideWhenNoShield));
        p.setProperty("readyColor", hex(readyColor));
        p.setProperty("blockingColor", hex(blockingColor));
        p.setProperty("disabledColor", hex(disabledColor));
        p.setProperty("opponentColor", hex(opponentColor));
        p.setProperty("lowDurabilityColor", hex(lowDurabilityColor));
        p.setProperty("offsetX", Integer.toString(offsetX));
        p.setProperty("offsetY", Integer.toString(offsetY));
        p.setProperty("scalePercent", Integer.toString(scalePercent));
        p.setProperty("opacityPercent", Integer.toString(opacityPercent));
        p.setProperty("lowDurabilityPercent", Integer.toString(lowDurabilityPercent));
        p.setProperty("opponentSeconds", Integer.toString(opponentSeconds));
        p.setProperty("soundVolumePercent", Integer.toString(soundVolumePercent));
        p.store(w, "ShieldStatus configuration");
    }

    /** Reads what it can; anything missing or malformed keeps its default. */
    public static ShieldConfig load(Reader r) {
        ShieldConfig c = new ShieldConfig();
        Properties p = new Properties();
        try {
            p.load(r);
        } catch (IOException | IllegalArgumentException e) {
            return c;
        }
        c.enabled = bool(p, "enabled", c.enabled);
        c.style = num(p, "style", c.style);
        c.crosshairIndicator = bool(p, "crosshairIndicator", c.crosshairIndicator);
        c.slotHighlight = bool(p, "slotHighlight", c.slotHighlight);
        c.cooldownNumbers = bool(p, "cooldownNumbers", c.cooldownNumbers);
        c.progressBar = bool(p, "progressBar", c.progressBar);
        c.shieldIcon = bool(p, "shieldIcon", c.shieldIcon);
        c.durability = bool(p, "durability", c.durability);
        c.durabilityPercent = bool(p, "durabilityPercent", c.durabilityPercent);
        c.durabilityWhenReady = bool(p, "durabilityWhenReady", c.durabilityWhenReady);
        c.opponentTracking = bool(p, "opponentTracking", c.opponentTracking);
        c.soundNotification = bool(p, "soundNotification", c.soundNotification);
        c.hideWhenReady = bool(p, "hideWhenReady", c.hideWhenReady);
        c.hideWhenNoShield = bool(p, "hideWhenNoShield", c.hideWhenNoShield);
        c.readyColor = color(p, "readyColor", c.readyColor);
        c.blockingColor = color(p, "blockingColor", c.blockingColor);
        c.disabledColor = color(p, "disabledColor", c.disabledColor);
        c.opponentColor = color(p, "opponentColor", c.opponentColor);
        c.lowDurabilityColor = color(p, "lowDurabilityColor", c.lowDurabilityColor);
        c.offsetX = num(p, "offsetX", c.offsetX);
        c.offsetY = num(p, "offsetY", c.offsetY);
        c.scalePercent = num(p, "scalePercent", c.scalePercent);
        c.opacityPercent = num(p, "opacityPercent", c.opacityPercent);
        c.lowDurabilityPercent = num(p, "lowDurabilityPercent", c.lowDurabilityPercent);
        c.opponentSeconds = num(p, "opponentSeconds", c.opponentSeconds);
        c.soundVolumePercent = num(p, "soundVolumePercent", c.soundVolumePercent);
        c.validate();
        return c;
    }

    public static String hex(int rgb) {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    public static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean bool(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        if ("true".equalsIgnoreCase(v)) {
            return true;
        }
        if ("false".equalsIgnoreCase(v)) {
            return false;
        }
        return def;
    }

    private static int num(Properties p, String k, int def) {
        try {
            return Integer.parseInt(p.getProperty(k, "").trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int color(Properties p, String k, int def) {
        String v = p.getProperty(k);
        if (v == null) {
            return def;
        }
        v = v.trim();
        if (v.startsWith("#")) {
            v = v.substring(1);
        }
        if (v.length() != 6) {
            return def;
        }
        try {
            return Integer.parseInt(v, 16);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
