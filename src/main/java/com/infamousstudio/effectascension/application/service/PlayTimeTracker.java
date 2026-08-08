package com.infamousstudio.effectascension.application.service;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks playtime for all online players.
 * Updates profiles every minute and on quit.
 */
public class PlayTimeTracker {

    private final PlayerProfileService profileService;
    private final JavaPlugin plugin;
    private final Map<UUID, Long> loginTimes = new ConcurrentHashMap<>();

    public PlayTimeTracker(PlayerProfileService profileService, JavaPlugin plugin) {
        this.profileService = profileService;
        this.plugin = plugin;
    }

    /**
     * Mark player as logged in (start tracking).
     */
    public void onJoin(Player player) {
        loginTimes.put(player.getUniqueId(), System.currentTimeMillis());
    }

    /**
     * Save accumulated playtime and stop tracking.
     */
    public void onQuit(Player player) {
        UUID uuid = player.getUniqueId();
        Long loginTime = loginTimes.remove(uuid);
        if (loginTime == null) return;

        long sessionMs = System.currentTimeMillis() - loginTime;
        long sessionTicks = sessionMs / 50; // Convert ms to ticks (approx)

        PlayerProfile profile = profileService.getCached(uuid);
        if (profile != null) {
            profile.getStatistics().addPlayTimeTicks(sessionTicks);
            profile.markDirty();
        }
    }

    /**
     * Periodic save for all online players (called by scheduler).
     */
    public void saveAllOnline() {
        long now = System.currentTimeMillis();
        for (Map.Entry<UUID, Long> entry : loginTimes.entrySet()) {
            UUID uuid = entry.getKey();
            long sessionMs = now - entry.getValue();
            long sessionTicks = sessionMs / 50;

            PlayerProfile profile = profileService.getCached(uuid);
            if (profile != null) {
                profile.getStatistics().addPlayTimeTicks(sessionTicks);
                profile.markDirty();
            }
            // Reset login time to now
            entry.setValue(now);
        }
    }

    /**
     * Format playtime ticks to human-readable string.
     */
    public static String formatPlayTime(long ticks) {
        long seconds = ticks / 20;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        return String.format("%dh %02dm", hours, minutes);
    }
}