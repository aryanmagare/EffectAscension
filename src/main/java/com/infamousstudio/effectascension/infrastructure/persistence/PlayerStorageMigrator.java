package com.infamousstudio.effectascension.infrastructure.persistence;

import com.google.gson.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.nio.file.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PlayerStorageMigrator {

    private final JavaPlugin plugin;
    private final Logger logger;
    private final Path dataFolder;
    private static final int CURRENT_SCHEMA = 2;

    public PlayerStorageMigrator(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.dataFolder = plugin.getDataFolder().toPath().resolve("players");
    }

    public void migrateAll() {
        if (!Files.exists(dataFolder)) return;
        try {
            Files.list(dataFolder)
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".json"))
                    .forEach(this::migrateFile);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Migration failed", e);
        }
    }

    private void migrateFile(Path file) {
        try {
            String content = Files.readString(file);
            JsonObject json = JsonParser.parseString(content).getAsJsonObject();

            int schemaVersion = json.has("schemaVersion")
                    ? json.get("schemaVersion").getAsInt()
                    : 0;

            if (schemaVersion >= CURRENT_SCHEMA) return;

            // Migration 0 → 1: Add hasSeenTribute field
            if (schemaVersion < 1) {
                if (!json.has("hasSeenTribute")) {
                    json.addProperty("hasSeenTribute", true);
                }
                schemaVersion = 1;
            }

            // Migration 1 → 2: Convert Set to Map (amplifier = 0) and remove disabled effects
            if (schemaVersion < 2) {
                JsonArray oldPositives = json.getAsJsonArray("positiveEffects");
                JsonObject newPositives = new JsonObject();
                if (oldPositives != null) {
                    for (JsonElement elem : oldPositives) {
                        String name = elem.getAsString();
                        if (isEffectEnabled(name)) {
                            newPositives.addProperty(name, 0);
                        }
                    }
                }
                json.add("positiveEffects", newPositives);

                JsonArray oldNegatives = json.getAsJsonArray("negativeEffects");
                JsonObject newNegatives = new JsonObject();
                if (oldNegatives != null) {
                    for (JsonElement elem : oldNegatives) {
                        String name = elem.getAsString();
                        if (isEffectEnabled(name)) {
                            newNegatives.addProperty(name, 0);
                        }
                    }
                }
                json.add("negativeEffects", newNegatives);

                schemaVersion = 2;
            }

            json.addProperty("schemaVersion", schemaVersion);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Files.writeString(file, gson.toJson(json));
            logger.info("Migrated " + file.getFileName() + " to schema v" + schemaVersion);

        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to migrate file: " + file.getFileName(), e);
        }
    }

    private boolean isEffectEnabled(String name) {
        // Disabled effects that should never appear again
        return !name.equalsIgnoreCase("WITHER") &&
                !name.equalsIgnoreCase("REGENERATION") &&
                !name.equalsIgnoreCase("POISON");
    }
}