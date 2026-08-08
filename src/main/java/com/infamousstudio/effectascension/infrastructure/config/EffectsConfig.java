package com.infamousstudio.effectascension.infrastructure.config;

import com.infamousstudio.effectascension.domain.model.EffectCategory;
import com.infamousstudio.effectascension.domain.model.EffectType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads effects.yml and provides weight maps + amplifier overrides.
 */
public class EffectsConfig {
    private final JavaPlugin plugin;
    private final Map<EffectType, Integer> positiveWeights = new HashMap<>();
    private final Map<EffectType, Integer> negativeWeights = new HashMap<>();
    private final Map<EffectType, Integer> amplifiers = new HashMap<>();

    public EffectsConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "effects.yml");
        if (!file.exists()) plugin.saveResource("effects.yml", false);
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);

        positiveWeights.clear();
        negativeWeights.clear();
        amplifiers.clear();

        for (EffectType type : EffectType.values()) {
            String path = "effects." + type.name().toLowerCase();
            if (yaml.contains(path)) {
                boolean enabled = yaml.getBoolean(path + ".enabled", true);
                if (!enabled) continue;
                int weight = yaml.getInt(path + ".weight", 10);
                int amplifier = yaml.getInt(path + ".amplifier", 0);
                amplifiers.put(type, amplifier);
                if (type.getCategory() == EffectCategory.POSITIVE) {
                    positiveWeights.put(type, weight);
                } else {
                    negativeWeights.put(type, weight);
                }
            }
        }
    }

    public Map<EffectType, Integer> getPositiveWeights() { return positiveWeights; }
    public Map<EffectType, Integer> getNegativeWeights() { return negativeWeights; }
    public int getAmplifier(EffectType type) { return amplifiers.getOrDefault(type, 0); }
}