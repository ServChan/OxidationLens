package org.lts.oxidationlens;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class OxidationLensConfig {
    private static final int CURRENT_CONFIG_VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile OxidationLensConfig current = defaults();

    public int configVersion = CURRENT_CONFIG_VERSION;
    public boolean holdToShow = true;
    public int lookDistance = 24;
    public boolean showForecast = true;
    public boolean showToolHint = true;
    public boolean showNearby = true;
    public int nearbyRadius = 6;
    public int nearbyLimit = 64;
    public boolean nearbyThroughWalls = false;

    public static void load() {
        Path configPath = configPath();
        OxidationLensConfig primary = read(configPath);
        if (primary != null) {
            boolean migrated = primary.configVersion < CURRENT_CONFIG_VERSION;
            current = sanitize(primary);
            if (migrated) {
                try {
                    writeAtomically(configPath, current);
                } catch (IOException exception) {
                    OxidationLensClient.LOGGER.warn("Could not save migrated {}", configPath, exception);
                }
            }
            return;
        }

        OxidationLensConfig backup = read(backupPath(configPath));
        current = sanitize(backup == null ? defaults() : backup);
        try {
            writeAtomically(configPath, current, false);
        } catch (IOException exception) {
            OxidationLensClient.LOGGER.warn("Could not create {}", configPath, exception);
        }
    }

    static OxidationLensConfig load(Path path) {
        OxidationLensConfig loaded = read(path);
        if (loaded == null) {
            loaded = read(backupPath(path));
        }
        return sanitize(loaded == null ? defaults() : loaded);
    }

    private static OxidationLensConfig read(Path path) {
        if (!Files.isRegularFile(path)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            return GSON.fromJson(reader, OxidationLensConfig.class);
        } catch (IOException | RuntimeException exception) {
            OxidationLensClient.LOGGER.warn("Could not read {}", path, exception);
            return null;
        }
    }

    public static OxidationLensConfig current() {
        return current;
    }

    public static OxidationLensConfig currentCopy() {
        return copyOf(current);
    }

    public static boolean save(OxidationLensConfig config) {
        OxidationLensConfig clean = sanitize(copyOf(config));
        Path configPath = configPath();
        try {
            writeAtomically(configPath, clean);
            current = clean;
            return true;
        } catch (IOException exception) {
            OxidationLensClient.LOGGER.error("Could not save {}", configPath, exception);
            return false;
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("oxidationlens.json");
    }

    static void writeAtomically(Path path, OxidationLensConfig config) throws IOException {
        writeAtomically(path, config, true);
    }

    private static void writeAtomically(Path path, OxidationLensConfig config, boolean backupExisting) throws IOException {
        Files.createDirectories(path.getParent());
        Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
        Path backup = backupPath(path);
        try (Writer writer = Files.newBufferedWriter(temporary)) {
            GSON.toJson(sanitize(copyOf(config)), writer);
        }
        if (backupExisting && Files.isRegularFile(path)) {
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Path backupPath(Path path) {
        return path.resolveSibling(path.getFileName() + ".bak");
    }

    private static OxidationLensConfig sanitize(OxidationLensConfig config) {
        config.configVersion = CURRENT_CONFIG_VERSION;
        config.lookDistance = clamp(config.lookDistance, 4, 64);
        config.nearbyRadius = clamp(config.nearbyRadius, 2, 16);
        config.nearbyLimit = clamp(config.nearbyLimit, 8, 256);
        return config;
    }

    private static OxidationLensConfig defaults() {
        return new OxidationLensConfig();
    }

    private static OxidationLensConfig copyOf(OxidationLensConfig source) {
        return GSON.fromJson(GSON.toJson(source), OxidationLensConfig.class);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
