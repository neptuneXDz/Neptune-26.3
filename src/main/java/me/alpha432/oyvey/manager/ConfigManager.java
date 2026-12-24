package me.alpha432.oyvey.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.EnumConverter;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.traits.Jsonable;
import net.fabricmc.loader.api.FabricLoader;
import org.joml.Vector2f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedList;
import java.util.List;

public class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("NeptuniaConfig");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getGameDir().resolve("neptunia");
    private static final Path LEGACY_PATH = FabricLoader.getInstance().getGameDir().resolve("oyvey");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final List<Jsonable> jsonables = new LinkedList<>();

    public void addConfig(Jsonable jsonable) {
        if (jsonable != null && !jsonables.contains(jsonable)) jsonables.add(jsonable);
    }

    public synchronized void load() {
        try {
            Files.createDirectories(CONFIG_PATH);
        } catch (IOException exception) {
            LOGGER.error("Could not create Neptunia config directory: {}", CONFIG_PATH, exception);
            return;
        }

        for (Jsonable jsonable : jsonables) {
            String fileName = jsonable.getFileName();
            if (fileName == null || fileName.isBlank()) {
                LOGGER.warn("Skipping config without a file name: {}", jsonable.getClass().getName());
                continue;
            }

            Path path = CONFIG_PATH.resolve(fileName).normalize();
            if (!path.startsWith(CONFIG_PATH)) {
                LOGGER.warn("Skipping config path outside config directory: {}", fileName);
                continue;
            }

            try {
                if (!Files.isRegularFile(path)) {
                    Path legacyFile = LEGACY_PATH.resolve(fileName).normalize();
                    if (legacyFile.startsWith(LEGACY_PATH) && Files.isRegularFile(legacyFile)) {
                        Files.copy(legacyFile, path);
                        LOGGER.info("Migrated legacy config: {}", fileName);
                    }
                }
                if (Files.isRegularFile(path)) {
                    jsonable.fromJson(JsonParser.parseString(Files.readString(path)));
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to load config file: {}", fileName, exception);
            }
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(CONFIG_PATH);
        } catch (IOException exception) {
            LOGGER.error("Could not create Neptunia config directory: {}", CONFIG_PATH, exception);
            return;
        }

        for (Jsonable jsonable : jsonables) {
            String fileName = jsonable.getFileName();
            if (fileName == null || fileName.isBlank()) continue;

            Path path = CONFIG_PATH.resolve(fileName).normalize();
            if (!path.startsWith(CONFIG_PATH)) {
                LOGGER.warn("Skipping config path outside config directory: {}", fileName);
                continue;
            }

            Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
            try {
                JsonElement json = jsonable.toJson();
                Files.writeString(temporary, GSON.toJson(json));
                try {
                    Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to save config file: {}", fileName, exception);
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException cleanupException) {
                    LOGGER.warn("Could not remove temporary config file: {}", temporary, cleanupException);
                }
            }
        }
    }

    public Path getConfigDirectory() {
        return CONFIG_PATH;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void setValueFromJson(Feature feature, Setting setting, JsonElement element) {
        if (element == null || element.isJsonNull()) return;
        switch (setting.getType()) {
            case "Boolean" -> setting.setValue(element.getAsBoolean());
            case "Double" -> setting.setValue(element.getAsDouble());
            case "Float" -> setting.setValue(element.getAsFloat());
            case "Integer" -> setting.setValue(element.getAsInt());
            case "String" -> setting.setValue(element.getAsString());
            case "Bind" -> setting.setValue(new Bind(element.getAsInt()));
            case "Color" -> {
                try {
                    String[] parts = element.getAsString().split(",");
                    if (parts.length == 4) {
                        int r = Integer.parseInt(parts[0].trim());
                        int g = Integer.parseInt(parts[1].trim());
                        int b = Integer.parseInt(parts[2].trim());
                        int a = Integer.parseInt(parts[3].trim());
                        setting.setValue(new Color(r, g, b, a));
                    } else {
                        throw new IllegalArgumentException("Expected four colour components");
                    }
                } catch (Exception exception) {
                    LOGGER.error("Invalid colour for {}.{}", feature.getName(), setting.getName(), exception);
                }
            }
            case "Pos" -> {
                try {
                    String[] parts = element.getAsString().split(",");
                    if (parts.length == 2) {
                        float x = Float.parseFloat(parts[0].trim());
                        float y = Float.parseFloat(parts[1].trim());
                        if (!Float.isFinite(x) || !Float.isFinite(y)) {
                            throw new IllegalArgumentException("Position must be finite");
                        }
                        setting.setValue(new Vector2f(x, y));
                    } else {
                        throw new IllegalArgumentException("Expected two position components");
                    }
                } catch (Exception exception) {
                    LOGGER.error("Invalid position for {}.{}", feature.getName(), setting.getName(), exception);
                }
            }
            case "Enum" -> {
                try {
                    EnumConverter converter = new EnumConverter(((Enum) setting.getValue()).getDeclaringClass());
                    Enum value = converter.doBackward(element);
                    setting.setValue(value);
                } catch (Exception exception) {
                    LOGGER.error("Invalid enum for {}.{}", feature.getName(), setting.getName(), exception);
                }
            }
            default -> LOGGER.error("Unknown setting type for {}.{}", feature.getName(), setting.getName());
        }
    }
}