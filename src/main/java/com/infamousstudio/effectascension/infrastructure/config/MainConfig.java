package com.infamousstudio.effectascension.infrastructure.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class MainConfig {
    private final JavaPlugin plugin;
    private FileConfiguration config;

    public MainConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public int getSaveIntervalTicks() { return config.getInt("save-interval-ticks", 6000); }
    public int getPlaytimeSaveIntervalTicks() { return config.getInt("playtime-save-interval-ticks", 1200); }
    public boolean isBackupOnStart() { return config.getBoolean("backup.on-start", true); }
    public int getMaxBackups() { return config.getInt("backup.max-backups", 10); }
    public boolean isDebug() { return config.getBoolean("debug", false); }
    public int[] getStreakMilestones() { return config.getIntegerList("streak-rewards.milestones").stream().mapToInt(Integer::intValue).toArray(); }
    public int[] getStreakBonusEffects() { return config.getIntegerList("streak-rewards.bonus-effects").stream().mapToInt(Integer::intValue).toArray(); }
    public int getDeathStreakProtectionThreshold() { return config.getInt("death-streak.protection-threshold", 3); }
    public boolean isStreakRewardsEnabled() { return config.getBoolean("streak-rewards.enabled", true); }
    public boolean isDeathStreakProtectionEnabled() { return config.getBoolean("death-streak.enabled", true); }
    public boolean isTopPlayerEnabled() { return config.getBoolean("top-player.enabled", true); }
    public int getTopPlayerUpdateInterval() { return config.getInt("top-player.update-interval-ticks", 600); }
}