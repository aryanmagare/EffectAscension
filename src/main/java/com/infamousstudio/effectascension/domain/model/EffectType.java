package com.infamousstudio.effectascension.domain.model;

/**
 * All available permanent effects.
 * Each constant is mapped to a Bukkit PotionEffectType and category.
 */
public enum EffectType {
    // Positives
    SPEED(EffectCategory.POSITIVE, 0),
    STRENGTH(EffectCategory.POSITIVE, 0),
    REGENERATION(EffectCategory.POSITIVE, 0),
    RESISTANCE(EffectCategory.POSITIVE, 0),
    HASTE(EffectCategory.POSITIVE, 0),
    FIRE_RESISTANCE(EffectCategory.POSITIVE, 0),
    JUMP_BOOST(EffectCategory.POSITIVE, 0),
    NIGHT_VISION(EffectCategory.POSITIVE, 0),
    WATER_BREATHING(EffectCategory.POSITIVE, 0),
    DOLPHINS_GRACE(EffectCategory.POSITIVE, 0),

    // Negatives
    WEAKNESS(EffectCategory.NEGATIVE, 0),
    SLOWNESS(EffectCategory.NEGATIVE, 0),
    POISON(EffectCategory.NEGATIVE, 0),
    BLINDNESS(EffectCategory.NEGATIVE, 0),
    HUNGER(EffectCategory.NEGATIVE, 0),
    MINING_FATIGUE(EffectCategory.NEGATIVE, 0),
    NAUSEA(EffectCategory.NEGATIVE, 0),
    WITHER(EffectCategory.NEGATIVE, 0);

    private final EffectCategory category;
    private final int defaultAmplifier;

    EffectType(EffectCategory category, int defaultAmplifier) {
        this.category = category;
        this.defaultAmplifier = defaultAmplifier;
    }

    public EffectCategory getCategory() {
        return category;
    }

    public int getDefaultAmplifier() {
        return defaultAmplifier;
    }
}