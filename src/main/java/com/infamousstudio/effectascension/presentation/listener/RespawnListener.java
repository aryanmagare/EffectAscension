package com.infamousstudio.effectascension.presentation.listener;

import com.infamousstudio.effectascension.application.service.EffectSyncService;
import com.infamousstudio.effectascension.application.service.HUDService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class RespawnListener implements Listener {
    private final EffectSyncService syncService;
    private final HUDService hudService;

    public RespawnListener(EffectSyncService syncService, HUDService hudService) {
        this.syncService = syncService;
        this.hudService = hudService;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        var player = event.getPlayer();
        syncService.respawnSync(player);
        hudService.updateHUD(player);
    }
}