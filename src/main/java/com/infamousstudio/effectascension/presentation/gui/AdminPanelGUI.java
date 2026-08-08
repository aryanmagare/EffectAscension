package com.infamousstudio.effectascension.presentation.gui;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

/**
 * Admin panel for managing players' effects.
 */
public class AdminPanelGUI extends AbstractPaginatedGUI {

    private final PlayerProfileService profileService;

    public AdminPanelGUI(JavaPlugin plugin, Player admin, PlayerProfileService profileService) {
        super(plugin, admin);
        this.profileService = profileService;
    }

    @Override
    protected void buildPages() {
        Inventory page = createPage();
        int slot = 0;

        // List online players
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (slot >= getSize() - 9) break;
            PlayerProfile profile = profileService.getCached(online.getUniqueId());
            if (profile == null) continue;

            page.setItem(slot++, createItem(Material.PLAYER_HEAD,
                    "<yellow>" + online.getName() + "</yellow>",
                    "<green>+" + profile.getPositiveEffects().size() + " Positives</green>",
                    "<red>-" + profile.getNegativeEffects().size() + " Negatives</red>",
                    "<gray>K: " + profile.getStatistics().getKills() + " | D: " + profile.getStatistics().getDeaths() + "</gray>",
                    "<aqua>Click to manage</aqua>"));
        }
    }

    @Override
    protected String getTitle() {
        return "<red>⚙ Admin Panel</red>";
    }

    @Override
    protected int getSize() {
        return 54;
    }

    @Override
    protected void handleClick(int slot, ItemStack clicked, Player player) {
        // Open profile GUI for clicked player
        String playerName = clicked.getItemMeta().getDisplayName();
        // Strip color codes
        playerName = playerName.replaceAll("§[0-9a-fk-or]", "");
        Player target = Bukkit.getPlayerExact(playerName);
        if (target != null) {
            new PlayerProfileGUI(plugin, player, target.getUniqueId(), target.getName(), profileService).open();
        }
    }
}