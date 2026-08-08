package com.infamousstudio.effectascension.infrastructure.config;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;

/**
 * Loads and provides HUD configuration from hud.yml.
 */
public class HudConfig {
    private final JavaPlugin plugin;
    private YamlConfiguration yaml;

    public HudConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "hud.yml");
        if (!file.exists()) plugin.saveResource("hud.yml", false);
        yaml = YamlConfiguration.loadConfiguration(file);
    }

    // Scoreboard
    public boolean isScoreboardEnabled() { return yaml.getBoolean("scoreboard.enabled", true); }
    public String getScoreboardTitle() { return yaml.getString("scoreboard.title", "<gold>Effects</gold>"); }
    public List<String> getScoreboardLines() { return yaml.getStringList("scoreboard.lines"); }
    public int getScoreboardUpdateInterval() { return yaml.getInt("scoreboard.update-interval-ticks", 20); }

    // BossBar
    public boolean isBossBarEnabled() { return yaml.getBoolean("bossbar.enabled", true); }
    public String getBossBarText() { return yaml.getString("bossbar.text", ""); }
    public BarColor getBossBarColor() {
        try { return BarColor.valueOf(yaml.getString("bossbar.color", "YELLOW")); }
        catch (IllegalArgumentException e) { return BarColor.YELLOW; }
    }
    public BarStyle getBossBarStyle() {
        try { return BarStyle.valueOf(yaml.getString("bossbar.style", "SOLID")); }
        catch (IllegalArgumentException e) { return BarStyle.SOLID; }
    }

    // ActionBar
    public boolean isActionBarEnabled() { return yaml.getBoolean("actionbar.enabled", true); }
    public String getActionBarText() { return yaml.getString("actionbar.text", ""); }

    // Titles
    public boolean isTitlesEnabled() { return yaml.getBoolean("titles.enabled", true); }
    public String getStreakTitle() { return yaml.getString("titles.streak-title", ""); }
    public String getStreakSubtitle() { return yaml.getString("titles.streak-subtitle", ""); }
    public int getTitleFadeIn() { return yaml.getInt("titles.fade-in", 10); }
    public int getTitleStay() { return yaml.getInt("titles.stay", 40); }
    public int getTitleFadeOut() { return yaml.getInt("titles.fade-out", 10); }

    // Default player settings
    public boolean isDefaultHudEnabled() { return yaml.getBoolean("settings.default-hud-enabled", true); }
    public boolean isDefaultBossBarEnabled() { return yaml.getBoolean("settings.default-bossbar-enabled", true); }
    public boolean isDefaultActionBarEnabled() { return yaml.getBoolean("settings.default-actionbar-enabled", true); }
    public boolean isDefaultScoreboardEnabled() { return yaml.getBoolean("settings.default-scoreboard-enabled", true); }
}