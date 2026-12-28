package dev.shieldstatus;

import dev.shieldstatus.core.ShieldConfig;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigStore {
    private ConfigStore() {
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("shieldstatus.properties");
    }

    public static ShieldConfig load() {
        Path p = path();
        if (!Files.isRegularFile(p)) {
            return new ShieldConfig();
        }
        try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            return ShieldConfig.load(r);
        } catch (IOException | RuntimeException e) {
            ShieldStatusMod.LOGGER.warn("Could not read config, using defaults: {}", e.toString());
            return new ShieldConfig();
        }
    }

    public static void save(ShieldConfig c) {
        c.validate();
        Path p = path();
        Path tmp = p.resolveSibling("shieldstatus.properties.tmp");
        try {
            Files.createDirectories(p.getParent());
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                c.save(w);
            }
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            ShieldStatusMod.LOGGER.warn("Could not save config: {}", e.toString());
        }
    }
}
