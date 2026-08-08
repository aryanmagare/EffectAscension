package com.infamousstudio.effectascension.infrastructure.adventure;

import com.infamousstudio.effectascension.EffectAscensionPlugin;
import net.kyori.adventure.audience.Audience;
import org.bukkit.entity.Player;

/**
 * Provides Adventure audiences for players.
 * Paper exposes Player as Audience directly, no BukkitAudiences needed.
 */
public class AdventureManager {

    public AdventureManager() {
        // nothing to initialise
    }

    public AdventureManager(EffectAscensionPlugin effectAscensionPlugin) {
    }

    public Audience sender(Player player) {
        return player; // Player implements Audience
    }

    public void close() {
        // no resources to clean up
    }
}