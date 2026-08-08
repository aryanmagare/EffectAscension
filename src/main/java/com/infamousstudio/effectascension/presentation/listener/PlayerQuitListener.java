package com.infamousstudio.effectascension.presentation.listener;

import com.infamousstudio.effectascension.application.service.HUDService;
import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.application.service.PlayTimeTracker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {
    private final PlayerProfileService profileService;
    private final HUDService hudService;
    private final PlayTimeTracker playTimeTracker;

    public PlayerQuitListener(PlayerProfileService profileService,
                              HUDService hudService,
                              PlayTimeTracker playTimeTracker) {
        this.profileService = profileService;
        this.hudService = hudService;
        this.playTimeTracker = playTimeTracker;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        playTimeTracker.onQuit(player);
        hudService.destroyHUD(player);
        profileService.unloadProfile(player.getUniqueId());
    }
}