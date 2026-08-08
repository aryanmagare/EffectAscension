package com.infamousstudio.effectascension.presentation.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.time.Duration;

/**
 * Sends title/subtitle to a player (for kill streak milestones).
 */
public class TitleHUD {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    /**
     * Shows a streak milestone title.
     */
    public void showStreakTitle(Player player, int streak, String titleConfig, String subtitleConfig,
                                int fadeIn, int stay, int fadeOut) {
        String titleText = titleConfig.replace("<streak>", String.valueOf(streak));
        String subtitleText = subtitleConfig.replace("<streak>", String.valueOf(streak));

        Component title = miniMessage.deserialize(titleText);
        Component subtitle = miniMessage.deserialize(subtitleText);

        Title.Times times = Title.Times.times(
                Duration.ofMillis(fadeIn * 50L),   // ticks to ms
                Duration.ofMillis(stay * 50L),
                Duration.ofMillis(fadeOut * 50L)
        );

        Title fullTitle = Title.title(title, subtitle, times);
        player.showTitle(fullTitle);
    }
}