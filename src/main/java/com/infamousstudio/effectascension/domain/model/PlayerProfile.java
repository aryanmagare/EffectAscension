package com.infamousstudio.effectascension.domain.model;

import java.util.*;

public class PlayerProfile {
    private UUID uuid;
    private String username;
    private PlayerStatistics statistics;
    private Map<EffectType, Integer> positiveEffects;   // effect -> amplifier
    private Map<EffectType, Integer> negativeEffects;   // effect -> amplifier
    private ProtectionData protection;
    private PlayerSettings settings;
    private boolean dirty;
    private boolean hasSeenTribute;

    public PlayerProfile(UUID uuid, String username) {
        this();
        this.uuid = uuid;
        this.username = username;
        this.dirty = true;
        this.hasSeenTribute = false;
    }

    private PlayerProfile() {
        this.statistics = new PlayerStatistics();
        this.positiveEffects = new HashMap<>();
        this.negativeEffects = new HashMap<>();
        this.protection = new ProtectionData();
        this.settings = new PlayerSettings();
        this.hasSeenTribute = true;
    }

    public UUID getUuid() { return uuid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; markDirty(); }

    public PlayerStatistics getStatistics() { return statistics; }

    public Map<EffectType, Integer> getPositiveEffects() {
        return Collections.unmodifiableMap(positiveEffects);
    }

    public Map<EffectType, Integer> getNegativeEffects() {
        return Collections.unmodifiableMap(negativeEffects);
    }

    public int getPositiveAmplifier(EffectType type) {
        return positiveEffects.getOrDefault(type, -1);
    }

    public int getNegativeAmplifier(EffectType type) {
        return negativeEffects.getOrDefault(type, -1);
    }

    public boolean hasPositiveEffect(EffectType type) {
        return positiveEffects.containsKey(type);
    }

    public boolean hasNegativeEffect(EffectType type) {
        return negativeEffects.containsKey(type);
    }

    public void addPositive(EffectType type, int amplifier) {
        if (type.getCategory() != EffectCategory.POSITIVE)
            throw new IllegalArgumentException("Not a positive effect");
        positiveEffects.put(type, amplifier);
        markDirty();
    }

    public void removePositive(EffectType type) {
        if (positiveEffects.remove(type) != null) {
            markDirty();
        }
    }

    public void addNegative(EffectType type, int amplifier) {
        if (type.getCategory() != EffectCategory.NEGATIVE)
            throw new IllegalArgumentException("Not a negative effect");
        negativeEffects.put(type, amplifier);
        markDirty();
    }

    public void removeNegative(EffectType type) {
        if (negativeEffects.remove(type) != null) {
            markDirty();
        }
    }

    public ProtectionData getProtection() { return protection; }
    public PlayerSettings getSettings() { return settings; }

    public boolean isDirty() { return dirty; }
    public void markDirty() { this.dirty = true; }
    public void markClean() { this.dirty = false; }

    public boolean hasSeenTribute() { return hasSeenTribute; }
    public void markTributeSeen() { this.hasSeenTribute = true; markDirty(); }
}