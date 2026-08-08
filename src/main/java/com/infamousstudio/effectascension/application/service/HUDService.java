package com.infamousstudio.effectascension.application.service;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.infrastructure.config.HudConfig;
import com.infamousstudio.effectascension.presentation.hud.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HUDService {

    private final PlayerProfileService profileService;
    private final HudConfig hudConfig;
    private final JavaPlugin plugin;
    private final TopPlayerHUD topPlayerHUD;
    private final Map<UUID, ScoreboardHUD> scoreboards = new ConcurrentHashMap<>();
    private final Map<UUID, BossBarHUD> bossBars = new ConcurrentHashMap<>();
    private final Map<UUID, ActionBarHUD> actionBars = new ConcurrentHashMap<>();
    private final TitleHUD titleHUD = new TitleHUD();

    public HUDService(PlayerProfileService profileService, HudConfig hudConfig, JavaPlugin plugin,
                      TopPlayerHUD topPlayerHUD) {
        this.profileService = profileService;
        this.hudConfig = hudConfig;
        this.plugin = plugin;
        this.topPlayerHUD = topPlayerHUD;
    }

    public void createHUD(Player player) {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) return;

        UUID uuid = player.getUniqueId();

        // Scoreboard – always create
        try {
            ScoreboardHUD sb = new ScoreboardHUD(player, hudConfig.getScoreboardTitle());
            scoreboards.put(uuid, sb);
            plugin.getLogger().info("Scoreboard created for " + player.getName());
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to create scoreboard: " + e.getMessage());
        }

        // BossBar
        try {
            if (hudConfig.isBossBarEnabled()) {
                BossBarHUD bb = new BossBarHUD(player, hudConfig.getBossBarText(),
                        hudConfig.getBossBarColor(), hudConfig.getBossBarStyle());
                bossBars.put(uuid, bb);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to create BossBar: " + e.getMessage());
        }

        // ActionBar
        ActionBarHUD ab = new ActionBarHUD(player);
        actionBars.put(uuid, ab);

        updateHUD(player);
    }

    public void updateHUD(Player player) {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) return;

        UUID uuid = player.getUniqueId();

        ScoreboardHUD sb = scoreboards.get(uuid);
        if (sb != null && sb.isActive()) {
            String topKiller = (topPlayerHUD != null) ? topPlayerHUD.getFormatted() : "§7Top Killer: N/A";
            sb.setTopKillerText(topKiller);
            sb.update(profile, hudConfig.getScoreboardLines());
        }

        BossBarHUD bb = bossBars.get(uuid);
        if (bb != null && bb.isActive()) {
            bb.update(profile, hudConfig.getBossBarText());
        }

        ActionBarHUD ab = actionBars.get(uuid);
        if (ab != null && ab.isActive()) {
            ab.update(profile, hudConfig.getActionBarText());
        }
    }

    public void showStreakTitle(Player player, int streak) {
        if (hudConfig.isTitlesEnabled()) {
            titleHUD.showStreakTitle(player, streak,
                    hudConfig.getStreakTitle(), hudConfig.getStreakSubtitle(),
                    hudConfig.getTitleFadeIn(), hudConfig.getTitleStay(), hudConfig.getTitleFadeOut());
        }
    }

    public void destroyHUD(Player player) {
        UUID uuid = player.getUniqueId();
        ScoreboardHUD sb = scoreboards.remove(uuid);
        if (sb != null) sb.destroy();
        BossBarHUD bb = bossBars.remove(uuid);
        if (bb != null) bb.destroy();
        actionBars.remove(uuid);
    }

    public void toggleHUD(Player player) {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) return;
        boolean current = profile.getSettings().isHudEnabled();
        profile.getSettings().setHudEnabled(!current);
        profile.markDirty();
        if (!current) {
            createHUD(player);
        } else {
            destroyHUD(player);
        }
    }
}