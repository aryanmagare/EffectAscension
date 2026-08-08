package com.infamousstudio.effectascension.application.service;

import com.infamousstudio.effectascension.presentation.gui.AdminPanelGUI;
import com.infamousstudio.effectascension.presentation.gui.MainEffectGUI;
import com.infamousstudio.effectascension.presentation.gui.PlayerProfileGUI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

/**
 * Service for opening GUIs.
 */
public class GUIService {

    private final JavaPlugin plugin;
    private final PlayerProfileService profileService;

    public GUIService(JavaPlugin plugin, PlayerProfileService profileService) {
        this.plugin = plugin;
        this.profileService = profileService;
    }

    /**
     * Open the player's own effects GUI.
     */
    public void openMainGUI(Player player) {
        new MainEffectGUI(plugin, player, profileService).open();
    }

    /**
     * Open another player's profile GUI.
     */
    public void openProfileGUI(Player viewer, UUID targetUuid, String targetName) {
        new PlayerProfileGUI(plugin, viewer, targetUuid, targetName, profileService).open();
    }

    /**
     * Open admin panel.
     */
    public void openAdminGUI(Player admin) {
        new AdminPanelGUI(plugin, admin, profileService).open();
    }
}