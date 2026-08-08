package com.infamousstudio.effectascension.infrastructure.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MessagesConfig {
    private final JavaPlugin plugin;
    private YamlConfiguration yaml;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private String prefix;

    public MessagesConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        yaml = YamlConfiguration.loadConfiguration(file);
        prefix = yaml.getString("prefix", "");
    }

    /**
     * Get a message WITHOUT prefix (for tribute, broadcasts).
     */
    public Component getRaw(String key, String... replacements) {
        String raw = yaml.getString(key, "<red>Missing: " + key + "</red>");
        return miniMessage.deserialize(replacePlaceholders(raw, replacements));
    }

    /**
     * Get a message WITH prefix auto-prepended.
     */
    public Component get(String key, String... replacements) {
        String raw = yaml.getString(key, "<red>Missing: " + key + "</red>");
        String full = prefix + raw;
        return miniMessage.deserialize(replacePlaceholders(full, replacements));
    }

    /**
     * Get multiple lines as an array of Components (for tribute).
     */
    public Component[] getLines(String baseKey, int count) {
        Component[] lines = new Component[count];
        for (int i = 1; i <= count; i++) {
            String key = baseKey + ".line" + i;
            String raw = yaml.getString(key, "");
            if (raw.isEmpty()) {
                lines[i - 1] = Component.empty();
            } else {
                lines[i - 1] = miniMessage.deserialize(raw);
            }
        }
        return lines;
    }

    /**
     * Checks if a message key exists in the YAML file.
     * Used by EffectCommand to show only existing usage lines.
     */
    public boolean hasMessage(String key) {
        return yaml.contains(key);
    }

    private String replacePlaceholders(String raw, String... replacements) {
        for (int i = 0; i < replacements.length - 1; i += 2) {
            raw = raw.replace("<" + replacements[i] + ">", replacements[i + 1]);
        }
        return raw;
    }
}