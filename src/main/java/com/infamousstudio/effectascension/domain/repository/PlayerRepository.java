package com.infamousstudio.effectascension.domain.repository;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Data access for PlayerProfile. All I/O is asynchronous.
 */
public interface PlayerRepository {
    CompletableFuture<PlayerProfile> load(UUID uuid);
    CompletableFuture<Void> save(PlayerProfile profile);
    CompletableFuture<Boolean> exists(UUID uuid);
    CompletableFuture<Void> saveAll();
}