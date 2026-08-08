package com.infamousstudio.effectascension.presentation.hud;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

public class ActionBarHUD {

    private final Player player;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private boolean active = true;

    public ActionBarHUD(Player player) {
        this.player = player;
    }

    public void update(PlayerProfile profile, String textConfig) {
        if (!active) return;
        String processed = textConfig
                .replace("<positives>", String.valueOf(profile.getPositiveEffects().size()))
                .replace("<negatives>", String.valueOf(profile.getNegativeEffects().size()))
                .replace("<kills>", String.valueOf(profile.getStatistics().getKills()))
                .replace("<streak>", String.valueOf(profile.getStatistics().getCurrentKillStreak()));
        Component component = miniMessage.deserialize(processed);
        Audience audience = player;
        audience.sendActionBar(component);
    }

    public void setActive(boolean active) { this.active = active; }
    public boolean isActive() { return active; }
}