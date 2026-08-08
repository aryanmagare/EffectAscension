package com.infamousstudio.effectascension.application.command;

import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Shows plugin info.
 */
public class AboutSubCommand implements EffectCommand.SubCommand {

    private final MessagesConfig messages;

    public AboutSubCommand(MessagesConfig messages) {
        this.messages = messages;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Audience audience = (sender instanceof Player p) ? p : sender;
        audience.sendMessage(messages.get("command.about.line1"));
        audience.sendMessage(messages.get("command.about.line2"));
        audience.sendMessage(messages.get("command.about.line3"));
        audience.sendMessage(messages.get("command.about.line4"));
        audience.sendMessage(messages.get("command.about.line5"));
    }

    @Override
    public String getPermission() {
        return "effectascension.about";
    }
}