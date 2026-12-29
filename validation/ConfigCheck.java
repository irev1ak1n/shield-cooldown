import dev.shieldstatus.ShieldConfig;

import java.nio.file.Files;
import java.nio.file.Path;

/** Plain-Java check of ShieldConfig. Run with scripts/check-config.sh. */
public class ConfigCheck {
    static int failed;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "ok    " : "FAIL  ") + name);
        if (!ok) {
            failed++;
        }
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("shieldcfg");
        Path file = dir.resolve("shieldstatus.json");

        // defaults
        check("default hold 0.25", ShieldConfig.holdDrop == 0.25);
        check("default block 0.23", ShieldConfig.blockDrop == 0.23);
        check("default colors", ShieldConfig.color(0) == 0x40FF40 && ShieldConfig.color(1) == 0xFF2626 && ShieldConfig.color(2) == 0xFFE61A);
        check("toggles on by default", ShieldConfig.lowerEnabled && ShieldConfig.colorEnabled);

        // slider range and precision
        check("clamp low", ShieldConfig.clampDrop(-1) == 0);
        check("clamp high", ShieldConfig.clampDrop(5) == ShieldConfig.MAX_DROP);
        check("round to 0.01", ShieldConfig.clampDrop(0.234) == 0.23 && ShieldConfig.clampDrop(0.236) == 0.24);
        check("NaN becomes 0", ShieldConfig.clampDrop(Double.NaN) == 0);
        check("steps of 0.01 over full range", (int) Math.round(ShieldConfig.MAX_DROP * 100) == 60);

        // hex parsing
        check("hex #RRGGBB", ShieldConfig.parseHex("#40ff40") == 0x40FF40);
        check("hex without #", ShieldConfig.parseHex("FFE61A") == 0xFFE61A);
        check("hex short form", ShieldConfig.parseHex("#f80") == 0xFF8800);
        check("hex partial rejected", ShieldConfig.parseHex("#40FF") == -1);
        check("hex invalid rejected", ShieldConfig.parseHex("#GG0000") == -1);
        check("hex empty rejected", ShieldConfig.parseHex("") == -1 && ShieldConfig.parseHex(null) == -1);
        check("hex too long rejected", ShieldConfig.parseHex("#1234567") == -1);
        check("hex format", ShieldConfig.toHex(0x0A0B0C).equals("#0A0B0C"));

        // rgb and hex stay in step
        ShieldConfig.setColor(0, 0x123456);
        check("multiplier from color", Math.abs(ShieldConfig.multiplier(0)[0] - 0x12 / 255f) < 1e-6
                && Math.abs(ShieldConfig.multiplier(0)[2] - 0x56 / 255f) < 1e-6);
        check("hex round trip", ShieldConfig.parseHex(ShieldConfig.toHex(ShieldConfig.color(0))) == 0x123456);

        // save and load
        ShieldConfig.setHold(0.4);
        ShieldConfig.setBlock(0.1);
        ShieldConfig.setLowerEnabled(false);
        ShieldConfig.setColorEnabled(false);
        ShieldConfig.setColor(2, 0xABCDEF);
        ShieldConfig.save(file);
        ShieldConfig.resetAll();
        ShieldConfig.load(file);
        check("load keeps heights", ShieldConfig.holdDrop == 0.4 && ShieldConfig.blockDrop == 0.1);
        check("load keeps toggles", !ShieldConfig.lowerEnabled && !ShieldConfig.colorEnabled);
        check("load keeps colors", ShieldConfig.color(2) == 0xABCDEF && ShieldConfig.color(0) == 0x123456);
        check("toggles are independent of saved values", ShieldConfig.holdDrop == 0.4);

        // reset
        ShieldConfig.resetColor(0);
        check("reset one color", ShieldConfig.color(0) == 0x40FF40 && ShieldConfig.color(2) == 0xABCDEF);
        ShieldConfig.resetAll();
        check("reset all", ShieldConfig.holdDrop == 0.25 && ShieldConfig.blockDrop == 0.23 && ShieldConfig.lowerEnabled
                && ShieldConfig.colorEnabled && ShieldConfig.color(2) == 0xFFE61A);

        // corrupted and partial files
        Files.writeString(file, "{ not json");
        ShieldConfig.load(file);
        check("corrupt file gives defaults", ShieldConfig.holdDrop == 0.25 && ShieldConfig.color(1) == 0xFF2626);
        check("corrupt file moved aside", Files.exists(dir.resolve("shieldstatus.json.broken")));

        Files.writeString(file, "[1,2,3]");
        ShieldConfig.load(file);
        check("wrong top level gives defaults", ShieldConfig.holdDrop == 0.25);

        Files.writeString(file, "{\"lowerShield\":{\"holdingHeight\":99,\"blockingHeight\":\"x\"},"
                + "\"shieldColors\":{\"ready\":\"#nothex\",\"disabled\":\"#00FF00\"}}");
        ShieldConfig.load(file);
        check("out of range value is clamped", ShieldConfig.holdDrop == ShieldConfig.MAX_DROP);
        check("wrong type falls back", ShieldConfig.blockDrop == 0.23);
        check("bad hex falls back", ShieldConfig.color(0) == 0x40FF40);
        check("good hex kept", ShieldConfig.color(1) == 0x00FF00);
        check("missing keys use defaults", ShieldConfig.lowerEnabled && ShieldConfig.color(2) == 0xFFE61A);

        ShieldConfig.load(dir.resolve("missing.json"));
        check("missing file gives defaults", ShieldConfig.holdDrop == 0.25);

        // writes only when something changed
        ShieldConfig.init(file);
        Files.deleteIfExists(file);
        ShieldConfig.saveIfDirty();
        check("no write when nothing changed", !Files.exists(file));
        ShieldConfig.setHold(0.3);
        ShieldConfig.saveIfDirty();
        check("write after a change", Files.exists(file));

        System.out.println(failed == 0 ? "ALL OK" : failed + " FAILED");
        System.exit(failed == 0 ? 0 : 1);
    }
}
