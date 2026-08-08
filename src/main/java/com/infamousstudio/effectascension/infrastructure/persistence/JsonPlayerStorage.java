package com.infamousstudio.effectascension.infrastructure.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.domain.repository.PlayerRepository;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * JSON file-based player storage. One file per UUID.
 */
public class JsonPlayerStorage implements PlayerRepository {

    private final Path dataFolder;
    private final Gson gson;

    public JsonPlayerStorage(JavaPlugin plugin) {
        this.dataFolder = plugin.getDataFolder().toPath().resolve("players");
        try {
            Files.createDirectories(dataFolder);
        } catch (IOException e) {
            throw new RuntimeException("Could not create player data folder", e);
        }
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public CompletableFuture<PlayerProfile> load(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            Path file = dataFolder.resolve(uuid.toString() + ".json");
            if (!Files.exists(file)) return null;
            try (Reader reader = Files.newBufferedReader(file)) {
                return gson.fromJson(reader, PlayerProfile.class);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load profile for " + uuid, e);
            }
        });
    }

    @Override
    public CompletableFuture<Void> save(PlayerProfile profile) {
        return CompletableFuture.runAsync(() -> {
            Path file = dataFolder.resolve(profile.getUuid().toString() + ".json");
            try (Writer writer = Files.newBufferedWriter(file)) {
                gson.toJson(profile, writer);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save profile for " + profile.getUuid(), e);
            }
        });
    }

    @Override
    public CompletableFuture<Boolean> exists(UUID uuid) {
        return CompletableFuture.supplyAsync(() ->
                Files.exists(dataFolder.resolve(uuid.toString() + ".json"))
        );
    }

    @Override
    public CompletableFuture<Void> saveAll() {
        // Managed externally via caching, not needed here.
        return CompletableFuture.completedFuture(null);
    }
}