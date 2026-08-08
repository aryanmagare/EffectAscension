package com.infamousstudio.effectascension.infrastructure.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class ProtectionConfig {
    private final JavaPlugin plugin;
    private YamlConfiguration yaml;

    public ProtectionConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "protection.yml");
        if (!file.exists()) plugin.saveResource("protection.yml", false);
        yaml = YamlConfiguration.loadConfiguration(file);
    }

    // placeholder getters for future use
}