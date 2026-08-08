package com.infamousstudio.effectascension.presentation.listener;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.application.service.EffectSyncService;
import com.infamousstudio.effectascension.application.service.HUDService;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import com.infamousstudio.effectascension.application.service.PlayTimeTracker;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PlayerJoinListener implements Listener {
    private final PlayerProfileService profileService;
    private final EffectSyncService syncService;
    private final HUDService hudService;
    private final MessagesConfig messages;
    private final Logger logger;
    private final PlayTimeTracker playTimeTracker;

    public PlayerJoinListener(PlayerProfileService profileService,
                              EffectSyncService syncService,
                              HUDService hudService,
                              MessagesConfig messages,
                              Logger logger,
                              PlayTimeTracker playTimeTracker) {
        this.profileService = profileService;
        this.syncService = syncService;
        this.hudService = hudService;
        this.messages = messages;
        this.logger = logger;
        this.playTimeTracker = playTimeTracker;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        PlayerProfile profile;
        try {
            profile = profileService.loadProfile(player.getUniqueId(), player.getName()).join();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Could not load profile for " + player.getName(), e);
            return;
        }

        // ─── First Join Tribute ───
        if (!profile.hasSeenTribute()) {
            Audience audience = player;
            Component[] lines = messages.getLines("first_join", 8);
            for (Component line : lines) {
                audience.sendMessage(line);
            }
            profile.markTributeSeen();
            profileService.saveProfile(player.getUniqueId());
        }

        syncService.syncEffects(player);
        hudService.createHUD(player);
        playTimeTracker.onJoin(player);
    }
}