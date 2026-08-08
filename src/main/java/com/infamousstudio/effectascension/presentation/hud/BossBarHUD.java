package com.infamousstudio.effectascension.presentation.hud;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

public class BossBarHUD {

    private final Player player;
    private final BossBar bossBar;
    private boolean active = true;

    public BossBarHUD(Player player, String text, BarColor color, BarStyle style) {
        this.player = player;
        this.bossBar = Bukkit.createBossBar("", color, style);
        this.bossBar.addPlayer(player);
        this.bossBar.setProgress(1.0);
    }

    public void update(PlayerProfile profile, String textConfig) {
        if (!active) return;
        String processed = textConfig
                .replace("<streak>", String.valueOf(profile.getStatistics().getCurrentKillStreak()))
                .replace("<best>", String.valueOf(profile.getStatistics().getHighestKillStreak()))
                .replace("<kills>", String.valueOf(profile.getStatistics().getKills()))
                .replace("<deaths>", String.valueOf(profile.getStatistics().getDeaths()));
        // Convert MiniMessage to legacy color codes for BossBar
        String legacy = convertMiniMessageToLegacy(processed);
        bossBar.setTitle(legacy);
    }

    public void setVisible(boolean visible) { bossBar.setVisible(visible); }

    public void destroy() {
        active = false;
        bossBar.removeAll();
    }

    public boolean isActive() { return active; }

    private String convertMiniMessageToLegacy(String mini) {
        return mini
                .replace("<black>", "§0").replace("<dark_blue>", "§1").replace("<dark_green>", "§2")
                .replace("<dark_aqua>", "§3").replace("<dark_red>", "§4").replace("<dark_purple>", "§5")
                .replace("<gold>", "§6").replace("<gray>", "§7").replace("<dark_gray>", "§8")
                .replace("<blue>", "§9").replace("<green>", "§a").replace("<aqua>", "§b")
                .replace("<red>", "§c").replace("<light_purple>", "§d").replace("<yellow>", "§e")
                .replace("<white>", "§f").replace("<bold>", "§l").replace("<italic>", "§o")
                .replace("<underlined>", "§n").replace("<strikethrough>", "§m").replace("<obfuscated>", "§k")
                .replace("<reset>", "§r").replaceAll("</[a-z_]+>", "").replaceAll("<[a-z_]+>", "");
    }
}