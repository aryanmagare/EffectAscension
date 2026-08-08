package com.infamousstudio.effectascension.application.command;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import net.kyori.adventure.audience.Audience;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.stream.Collectors;

public class InspectSubCommand implements EffectCommand.SubCommand {

    private final PlayerProfileService profileService;
    private final MessagesConfig messages;

    public InspectSubCommand(PlayerProfileService profileService, MessagesConfig messages) {
        this.profileService = profileService;
        this.messages = messages;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Audience audience = (sender instanceof Player p) ? p : sender;

        if (args.length < 2) {
            audience.sendMessage(messages.get("command.inspect.usage"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            audience.sendMessage(messages.get("command.inspect.player_not_found"));
            return;
        }

        PlayerProfile profile = profileService.getCached(target.getUniqueId());
        if (profile == null) {
            audience.sendMessage(messages.get("command.inspect.player_not_found"));
            return;
        }

        // Use .keySet() because getPositiveEffects() now returns a Map
        String positives = profile.getPositiveEffects().keySet().stream()
                .map(e -> format(e.name()))
                .collect(Collectors.joining(", "));
        String negatives = profile.getNegativeEffects().keySet().stream()
                .map(e -> format(e.name()))
                .collect(Collectors.joining(", "));

        audience.sendMessage(messages.get("command.inspect.header", "player", target.getName()));
        audience.sendMessage(messages.get("command.inspect.positives",
                "count", String.valueOf(profile.getPositiveEffects().size()),
                "effects", positives.isEmpty() ? "None" : positives));
        audience.sendMessage(messages.get("command.inspect.negatives",
                "count", String.valueOf(profile.getNegativeEffects().size()),
                "effects", negatives.isEmpty() ? "None" : negatives));
        audience.sendMessage(messages.get("command.inspect.stats",
                "kills", String.valueOf(profile.getStatistics().getKills()),
                "deaths", String.valueOf(profile.getStatistics().getDeaths()),
                "streak", String.valueOf(profile.getStatistics().getCurrentKillStreak())));
    }

    private String format(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase().replace("_", " ");
    }

    @Override
    public String getPermission() {
        return "effectascension.inspect";
    }
}