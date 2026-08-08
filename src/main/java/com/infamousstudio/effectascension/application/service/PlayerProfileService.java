package com.infamousstudio.effectascension.application.service;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.domain.repository.PlayerRepository;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerProfileService {
    private final PlayerRepository repository;
    private final Map<UUID, PlayerProfile> cache = new ConcurrentHashMap<>();
    private final JavaPlugin plugin;

    public PlayerProfileService(PlayerRepository repository, JavaPlugin plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    public PlayerProfile getCached(UUID uuid) {
        return cache.get(uuid);
    }

    public CompletableFuture<PlayerProfile> loadProfile(UUID uuid, String username) {
        return repository.exists(uuid).thenCompose(exists -> {
            if (exists) {
                return repository.load(uuid).thenApply(profile -> {
                    if (profile != null) {
                        profile.setUsername(username); // update name
                        cache.put(uuid, profile);
                    }
                    return profile;
                });
            } else {
                PlayerProfile newProfile = new PlayerProfile(uuid, username);
                cache.put(uuid, newProfile);
                return repository.save(newProfile).thenApply(v -> newProfile);
            }
        });
    }

    public void saveProfile(UUID uuid) {
        PlayerProfile profile = cache.get(uuid);
        if (profile != null && profile.isDirty()) {
            repository.save(profile).thenRun(profile::markClean);
        }
    }

    public void unloadProfile(UUID uuid) {
        saveProfile(uuid); // ensure saved
        cache.remove(uuid);
    }

    public void saveAllDirty() {
        cache.values().stream()
                .filter(PlayerProfile::isDirty)
                .forEach(p -> repository.save(p).join());
    }

    /**
     * Saves a player's profile immediately (blocks until complete).
     */
    public void saveProfileSync(UUID uuid) {
        PlayerProfile profile = cache.get(uuid);
        if (profile != null && profile.isDirty()) {
            try {
                repository.save(profile).join(); // block until saved
                profile.markClean();
            } catch (Exception e) {
                plugin.getLogger().log(java.util.logging.Level.SEVERE,
                        "Failed to save profile for " + uuid, e);
            }
        }
    }
}