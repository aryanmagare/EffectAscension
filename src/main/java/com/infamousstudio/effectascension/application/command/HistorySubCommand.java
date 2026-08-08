package com.infamousstudio.effectascension.application.command;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Shows the player's own stats and history.
 */
public class HistorySubCommand implements EffectCommand.SubCommand {

    private final PlayerProfileService profileService;
    private final MessagesConfig messages;

    public HistorySubCommand(PlayerProfileService profileService, MessagesConfig messages) {
        this.profileService = profileService;
        this.messages = messages;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.get("command.player_only"));
            return;
        }

        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) {
            return;
        }

        Audience audience = player;
        audience.sendMessage(messages.get("command.history.header"));
        audience.sendMessage(messages.get("command.history.stats",
                "kills", String.valueOf(profile.getStatistics().getKills()),
                "deaths", String.valueOf(profile.getStatistics().getDeaths()),
                "best", String.valueOf(profile.getStatistics().getHighestKillStreak())));
        audience.sendMessage(messages.get("command.history.positives_earned",
                "count", String.valueOf(profile.getStatistics().getPositiveEffectsEarned())));
        audience.sendMessage(messages.get("command.history.negatives_removed",
                "count", String.valueOf(profile.getStatistics().getNegativeEffectsRemoved())));
    }

    @Override
    public String getPermission() {
        return "effectascension.history";
    }
}