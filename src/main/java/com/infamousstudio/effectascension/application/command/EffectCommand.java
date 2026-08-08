package com.infamousstudio.effectascension.application.command;

import com.infamousstudio.effectascension.infrastructure.config.MessagesConfig;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class EffectCommand implements CommandExecutor {

    private final MessagesConfig messages;
    private final Map<String, SubCommand> subCommands = new HashMap<>();

    public EffectCommand(MessagesConfig messages) {
        this.messages = messages;
    }

    public void registerSub(String name, SubCommand cmd) {
        subCommands.put(name.toLowerCase(), cmd);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        Audience audience = (sender instanceof Player p) ? p : sender;

        if (args.length == 0) {
            // Send all usage lines (line1 to line7)
            for (int i = 1; i <= 7; i++) {
                String key = "command.usage.line" + i;
                if (messages.hasMessage(key)) {
                    audience.sendMessage(messages.get(key));
                }
            }
            return true;
        }

        String sub = args[0].toLowerCase();
        SubCommand cmd = subCommands.get(sub);

        if (cmd == null) {
            audience.sendMessage(messages.get("command.unknown"));
            return true;
        }

        if (!sender.hasPermission(cmd.getPermission())) {
            audience.sendMessage(messages.get("command.no_permission"));
            return true;
        }

        cmd.execute(sender, args);
        return true;
    }

    public interface SubCommand {
        void execute(CommandSender sender, String[] args);
        String getPermission();
    }
}