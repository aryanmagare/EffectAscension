package com.infamousstudio.effectascension.application.command;

import com.infamousstudio.effectascension.domain.service.EffectManager;
import com.infamousstudio.effectascension.infrastructure.config.*;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

/**
 * Reloads all configuration files and rebuilds the EffectManager.
 */
public class ReloadSubCommand implements EffectCommand.SubCommand {

    private final MainConfig mainConfig;
    private final EffectsConfig effectsConfig;
    private final MessagesConfig messagesConfig;
    private final HudConfig hudConfig;
    private final Consumer<EffectManager> effectManagerUpdater;

    public ReloadSubCommand(MainConfig mainConfig,
                            EffectsConfig effectsConfig,
                            MessagesConfig messagesConfig,
                            HudConfig hudConfig,
                            Consumer<EffectManager> effectManagerUpdater) {
        this.mainConfig = mainConfig;
        this.effectsConfig = effectsConfig;
        this.messagesConfig = messagesConfig;
        this.hudConfig = hudConfig;
        this.effectManagerUpdater = effectManagerUpdater;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Audience audience = (sender instanceof Player p) ? p : sender;
        try {
            mainConfig.reload();
            effectsConfig.reload();
            messagesConfig.reload();
            hudConfig.reload();

            EffectManager newManager = new EffectManager(
                    effectsConfig.getPositiveWeights(),
                    effectsConfig.getNegativeWeights()
            );
            effectManagerUpdater.accept(newManager);

            audience.sendMessage(messagesConfig.get("command.reload.success"));
        } catch (Exception e) {
            audience.sendMessage(messagesConfig.get("command.reload.failed"));
            e.printStackTrace();
        }
    }

    @Override
    public String getPermission() {
        return "effectascension.reload";
    }
}