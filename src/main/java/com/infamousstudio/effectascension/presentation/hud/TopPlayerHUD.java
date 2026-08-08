package com.infamousstudio.effectascension.presentation.hud;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Manages the "Top Killer" display in the sidebar or as a HUD element.
 * Updates periodically to show the player with the most kills online.
 */
public class TopPlayerHUD {

    private final PlayerProfileService profileService;
    private String topPlayer = "None";
    private int topKills = 0;

    public TopPlayerHUD(PlayerProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * Recalculates the top killer among online players.
     */
    public void update() {
        String best = "None";
        int bestKills = 0;

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = profileService.getCached(player.getUniqueId());
            if (profile != null && profile.getStatistics().getKills() > bestKills) {
                bestKills = profile.getStatistics().getKills();
                best = player.getName();
            }
        }

        this.topPlayer = best;
        this.topKills = bestKills;
    }

    public String getTopPlayer() {
        return topPlayer;
    }

    public int getTopKills() {
        return topKills;
    }

    /**
     * Returns a formatted string for HUD display.
     */
    public String getFormatted() {
        if (topKills == 0) {
            return "§7Top Killer: None";
        }
        return "§6Top Killer: §e" + topPlayer + " §7(§f" + topKills + "§7)";
    }
}