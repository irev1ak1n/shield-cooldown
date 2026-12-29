package dev.shieldstatus;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/** User settings. Has no Minecraft dependency, so it can be checked on its own. */
public final class ShieldConfig {
    public static final int READY = 0;
    public static final int DISABLED = 1;
    public static final int DELAY = 2;

    // The hand anchor sits 0.52 below the eye line. Past 0.6 it is below the screen at any field of view.
    public static final double MAX_HOLD = 0.40;
    public static final double MAX_DROP = 0.60;
    public static final double DEFAULT_HOLD = 0.25;
    public static final double DEFAULT_BLOCK = 0.23;
    public static final int[] DEFAULT_COLORS = {0x40FF40, 0xFF2626, 0xFFE61A};

    public static boolean lowerEnabled = true;
    public static boolean colorEnabled = true;
    public static double holdDrop = DEFAULT_HOLD;
    public static double blockDrop = DEFAULT_BLOCK;

    private static final int[] colors = DEFAULT_COLORS.clone();
    private static final float[][] multipliers = new float[3][3];
    private static Path file;
    private static boolean dirty;

    static {
        refreshMultipliers();
    }

    private ShieldConfig() {
    }

    public static int color(int state) {
        return colors[state];
    }

    /** Channel multipliers for the tint, 0 to 1. */
    public static float[] multiplier(int state) {
        return multipliers[state];
    }

    public static void setColor(int state, int rgb) {
        colors[state] = rgb & 0xFFFFFF;
        refreshMultipliers();
        dirty = true;
    }

    public static void setHold(double value) {
        holdDrop = clampDrop(value, MAX_HOLD);
        dirty = true;
    }

    public static void setBlock(double value) {
        blockDrop = clampDrop(value, MAX_DROP);
        dirty = true;
    }

    public static void setLowerEnabled(boolean on) {
        lowerEnabled = on;
        dirty = true;
    }

    public static void setColorEnabled(boolean on) {
        colorEnabled = on;
        dirty = true;
    }

    public static void resetColor(int state) {
        setColor(state, DEFAULT_COLORS[state]);
    }

    public static void resetAll() {
        lowerEnabled = true;
        colorEnabled = true;
        holdDrop = DEFAULT_HOLD;
        blockDrop = DEFAULT_BLOCK;
        System.arraycopy(DEFAULT_COLORS, 0, colors, 0, 3);
        refreshMultipliers();
        dirty = true;
    }

    public static double clampDrop(double value, double max) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0;
        }
        return Math.max(0, Math.min(max, value));
    }

    /** Parses "#RRGGBB", "RRGGBB" or "#RGB". Returns -1 for anything else, including partial input. */
    public static int parseHex(String text) {
        if (text == null) {
            return -1;
        }
        String s = text.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        if (s.length() == 3) {
            s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        }
        if (s.length() != 6) {
            return -1;
        }
        for (int i = 0; i < 6; i++) {
            if (Character.digit(s.charAt(i), 16) < 0) {
                return -1;
            }
        }
        return Integer.parseInt(s, 16);
    }

    public static String toHex(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    private static void refreshMultipliers() {
        for (int i = 0; i < 3; i++) {
            multipliers[i][0] = ((colors[i] >> 16) & 0xFF) / 255f;
            multipliers[i][1] = ((colors[i] >> 8) & 0xFF) / 255f;
            multipliers[i][2] = (colors[i] & 0xFF) / 255f;
        }
    }

    /** Sets the config file and loads it. Missing or broken files fall back to the defaults. */
    public static void init(Path path) {
        file = path;
        load(path);
    }

    public static void load(Path path) {
        resetAll();
        dirty = false;
        if (path == null || !Files.isRegularFile(path)) {
            return;
        }
        try {
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(text);
            if (!root.isJsonObject()) {
                throw new IllegalStateException("not an object");
            }
            read(root.getAsJsonObject());
        } catch (Exception e) {
            resetAll();
            dirty = false;
            try {
                Files.move(path, path.resolveSibling(path.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // The broken file stays where it is and is replaced on the next save.
            }
        }
    }

    private static void read(JsonObject root) {
        JsonObject lower = obj(root, "lowerShield");
        if (lower != null) {
            lowerEnabled = bool(lower, "enabled", true);
            holdDrop = number(lower, "holdingHeight", DEFAULT_HOLD, MAX_HOLD);
            blockDrop = number(lower, "blockingHeight", DEFAULT_BLOCK, MAX_DROP);
        }
        JsonObject tint = obj(root, "shieldColors");
        if (tint != null) {
            colorEnabled = bool(tint, "enabled", true);
            colors[READY] = color(tint, "ready", DEFAULT_COLORS[READY]);
            colors[DISABLED] = color(tint, "disabled", DEFAULT_COLORS[DISABLED]);
            colors[DELAY] = color(tint, "blockingDelay", DEFAULT_COLORS[DELAY]);
        }
        refreshMultipliers();
    }

    private static JsonObject obj(JsonObject parent, String key) {
        JsonElement e = parent.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }

    private static boolean bool(JsonObject o, String key, boolean fallback) {
        JsonElement e = o.get(key);
        if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
            return e.getAsBoolean();
        }
        return fallback;
    }

    private static double number(JsonObject o, String key, double fallback, double max) {
        JsonElement e = o.get(key);
        if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
            double v = e.getAsDouble();
            if (!Double.isNaN(v) && !Double.isInfinite(v)) {
                return clampDrop(v, max);
            }
        }
        return fallback;
    }

    private static int color(JsonObject o, String key, int fallback) {
        JsonElement e = o.get(key);
        if (e != null && e.isJsonPrimitive()) {
            if (e.getAsJsonPrimitive().isString()) {
                int v = parseHex(e.getAsString());
                return v >= 0 ? v : fallback;
            }
            if (e.getAsJsonPrimitive().isNumber()) {
                return e.getAsInt() & 0xFFFFFF;
            }
        }
        return fallback;
    }

    /** Writes the file only if something changed since the last load or save. */
    public static void saveIfDirty() {
        if (dirty && file != null) {
            save(file);
        }
    }

    public static void save(Path path) {
        JsonObject lower = new JsonObject();
        lower.addProperty("enabled", lowerEnabled);
        lower.addProperty("holdingHeight", holdDrop);
        lower.addProperty("blockingHeight", blockDrop);
        JsonObject tint = new JsonObject();
        tint.addProperty("enabled", colorEnabled);
        tint.addProperty("ready", toHex(colors[READY]));
        tint.addProperty("disabled", toHex(colors[DISABLED]));
        tint.addProperty("blockingDelay", toHex(colors[DELAY]));
        JsonObject root = new JsonObject();
        root.addProperty("configVersion", 1);
        root.add("lowerShield", lower);
        root.add("shieldColors", tint);
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            Files.write(tmp, new GsonBuilder().setPrettyPrinting().create().toJson(root).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            dirty = false;
        } catch (IOException ignored) {
            // Settings stay in memory; the next save tries again.
        }
    }
}
