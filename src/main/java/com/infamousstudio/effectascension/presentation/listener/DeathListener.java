package com.infamousstudio.effectascension.presentation.listener;

import com.infamousstudio.effectascension.application.service.*;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.domain.service.KillDeathProcessor;
import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.logging.Level;
import java.util.logging.Logger;

public class DeathListener implements Listener {
    private final PlayerProfileService profileService;
    private final KillDeathProcessor processor;
    private final EffectSyncService syncService;
    private final HUDService hudService;
    private final MessagesConfig messages;
    private final Logger logger;
    private final boolean debug;

    public DeathListener(PlayerProfileService profileService,
                         KillDeathProcessor processor,
                         EffectSyncService syncService,
                         HUDService hudService,
                         MessagesConfig messages,
                         Logger logger,
                         boolean debug) {
        this.profileService = profileService;
        this.processor = processor;
        this.syncService = syncService;
        this.hudService = hudService;
        this.messages = messages;
        this.logger = logger;
        this.debug = debug;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        PlayerProfile killerProfile = getProfileSafely(killer);
        PlayerProfile victimProfile = getProfileSafely(victim);
        if (killerProfile == null || victimProfile == null) return;

        // ─── Process killer ───
        KillDeathProcessor.KillResult killResult = processor.processKill(killerProfile);
        Audience killerAudience = killer;

        if (killResult.getRemovedNegative() != null) {
            killerAudience.sendMessage(messages.get("kill.negative_removed",
                    "effect", formatEffect(killResult.getRemovedNegative().name())));
        }
        if (killResult.getAddedPositive() != null) {
            killerAudience.sendMessage(messages.get("kill.positive_gained",
                    "effect", formatEffect(killResult.getAddedPositive().name())));
        }
        if (killResult.hasStreakReward()) {
            killerAudience.sendMessage(messages.get("kill.streak_reward",
                    "streak", String.valueOf(killResult.getStreakMilestone()),
                    "count", String.valueOf(killResult.getBonusPositives().size())));
            // Broadcast
            Component broadcast = messages.getRaw("broadcast.kill_streak",
                    "player", killer.getName(),
                    "streak", String.valueOf(killResult.getStreakMilestone()));
            Bukkit.getServer().sendMessage(broadcast);
            // Title
            hudService.showStreakTitle(killer, killResult.getStreakMilestone());
        }

        syncService.syncEffects(killer);
        hudService.updateHUD(killer);

        // ─── Process victim ───
        KillDeathProcessor.DeathResult deathResult = processor.processDeath(victimProfile);
        Audience victimAudience = victim;

        if (deathResult.getRemovedPositive() != null) {
            victimAudience.sendMessage(messages.get("death.positive_removed",
                    "effect", formatEffect(deathResult.getRemovedPositive().name())));
        }
        if (deathResult.isProtected()) {
            victimAudience.sendMessage(messages.get("death.protected"));
        } else if (deathResult.getAddedNegative() != null) {
            victimAudience.sendMessage(messages.get("death.negative_gained",
                    "effect", formatEffect(deathResult.getAddedNegative().name())));
        }

        hudService.updateHUD(victim);

        // Save
        profileService.saveProfile(killer.getUniqueId());
        profileService.saveProfile(victim.getUniqueId());

        if (debug) {
            logger.info(killer.getName() + " killed " + victim.getName() +
                    " | K: -" + killResult.getRemovedNegative() +
                    " +" + killResult.getAddedPositive() +
                    " | V: -" + deathResult.getRemovedPositive() +
                    " +" + deathResult.getAddedNegative() +
                    " | Protected: " + deathResult.isProtected());
        }
    }

    private String formatEffect(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase().replace("_", " ");
    }

    private PlayerProfile getProfileSafely(Player player) {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) {
            try {
                profile = profileService.loadProfile(player.getUniqueId(), player.getName()).join();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Could not load profile for " + player.getName(), e);
            }
        }
        return profile;
    }
}