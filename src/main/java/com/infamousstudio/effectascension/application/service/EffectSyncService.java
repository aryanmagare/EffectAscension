package com.infamousstudio.effectascension.application.service;

import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.logging.Logger;

public class EffectSyncService {
    private final PlayerProfileService profileService;
    private final JavaPlugin plugin;
    private final Logger logger;

    public EffectSyncService(PlayerProfileService profileService, JavaPlugin plugin) {
        this.profileService = profileService;
        this.plugin = plugin;
        this.logger = plugin.getLogger();
    }

    public void syncEffects(Player player) {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) return;
        clearAllEffects(player);
        applyStoredEffects(player, profile);
    }

    public void respawnSync(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                PlayerProfile profile = profileService.getCached(player.getUniqueId());
                if (profile == null) return;
                clearAllEffects(player);
                applyStoredEffects(player, profile);
                logger.info("Respawn sync for " + player.getName()
                        + " | +" + profile.getPositiveEffects().size()
                        + " -" + profile.getNegativeEffects().size());
            }
        }.runTaskLater(plugin, 2L);
    }

    private void clearAllEffects(Player player) {
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    private void applyStoredEffects(Player player, PlayerProfile profile) {
        for (var entry : profile.getPositiveEffects().entrySet()) {
            PotionEffectType bukkitType = PotionEffectType.getByName(entry.getKey().name());
            if (bukkitType != null) {
                player.addPotionEffect(new PotionEffect(
                        bukkitType,
                        PotionEffect.INFINITE_DURATION,
                        entry.getValue(),
                        true, false, true
                ));
            }
        }
        for (var entry : profile.getNegativeEffects().entrySet()) {
            PotionEffectType bukkitType = PotionEffectType.getByName(entry.getKey().name());
            if (bukkitType != null) {
                player.addPotionEffect(new PotionEffect(
                        bukkitType,
                        PotionEffect.INFINITE_DURATION,
                        entry.getValue(),
                        true, false, true
                ));
            }
        }
    }
}