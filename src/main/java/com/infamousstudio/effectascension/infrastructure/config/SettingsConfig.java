package com.infamousstudio.effectascension.infrastructure.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class SettingsConfig {
    private final JavaPlugin plugin;
    private YamlConfiguration yaml;

    public SettingsConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "settings.yml");
        if (!file.exists()) plugin.saveResource("settings.yml", false);
        yaml = YamlConfiguration.loadConfiguration(file);
    }

    public boolean isHudEnabledByDefault() {
        return yaml.getBoolean("defaults.hud-enabled", true);
    }
}