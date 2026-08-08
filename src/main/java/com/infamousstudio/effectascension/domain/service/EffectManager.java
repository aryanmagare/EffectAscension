package com.infamousstudio.effectascension.domain.service;

import com.infamousstudio.effectascension.domain.model.EffectCategory;
import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class EffectManager {

    private final Map<EffectType, Integer> positiveWeights;
    private final Map<EffectType, Integer> negativeWeights;
    private static final int MAX_AMPLIFIER = 1;   // level II

    public EffectManager(Map<EffectType, Integer> positiveWeights, Map<EffectType, Integer> negativeWeights) {
        this.positiveWeights = positiveWeights;
        this.negativeWeights = negativeWeights;
    }

    /**
     * For kills: returns a positive effect that can be newly added OR upgraded.
     */
    public EffectType selectPositiveForKill(PlayerProfile profile) {
        Set<EffectType> candidates = new HashSet<>();
        // effects already owned but below max level → upgradable
        for (var entry : profile.getPositiveEffects().entrySet()) {
            if (entry.getValue() < MAX_AMPLIFIER && positiveWeights.containsKey(entry.getKey())) {
                candidates.add(entry.getKey());
            }
        }
        // effects not owned at all
        for (EffectType type : positiveWeights.keySet()) {
            if (!profile.hasPositiveEffect(type)) {
                candidates.add(type);
            }
        }
        return weightedRandom(positiveWeights, candidates);
    }

    /**
     * For deaths: returns a negative effect that can be newly added OR upgraded.
     */
    public EffectType selectNegativeForDeath(PlayerProfile profile) {
        Set<EffectType> candidates = new HashSet<>();
        for (var entry : profile.getNegativeEffects().entrySet()) {
            if (entry.getValue() < MAX_AMPLIFIER && negativeWeights.containsKey(entry.getKey())) {
                candidates.add(entry.getKey());
            }
        }
        for (EffectType type : negativeWeights.keySet()) {
            if (!profile.hasNegativeEffect(type)) {
                candidates.add(type);
            }
        }
        return weightedRandom(negativeWeights, candidates);
    }

    /**
     * Removes a random positive effect from the profile, returning the removed type.
     */
    public EffectType removeRandomPositive(PlayerProfile profile) {
        Set<EffectType> current = new HashSet<>(profile.getPositiveEffects().keySet());
        if (current.isEmpty()) return null;
        EffectType toRemove = randomElement(current);
        profile.removePositive(toRemove);
        return toRemove;
    }

    /**
     * Removes a random negative effect.
     */
    public EffectType removeRandomNegative(PlayerProfile profile) {
        Set<EffectType> current = new HashSet<>(profile.getNegativeEffects().keySet());
        if (current.isEmpty()) return null;
        EffectType toRemove = randomElement(current);
        profile.removeNegative(toRemove);
        return toRemove;
    }

    private EffectType weightedRandom(Map<EffectType, Integer> weights, Set<EffectType> candidates) {
        List<EffectType> available = new ArrayList<>();
        int totalWeight = 0;
        for (EffectType type : candidates) {
            int w = weights.getOrDefault(type, 0);
            if (w > 0) {
                available.add(type);
                totalWeight += w;
            }
        }
        if (available.isEmpty() || totalWeight == 0) return null;
        int random = ThreadLocalRandom.current().nextInt(totalWeight);
        int cumulative = 0;
        for (EffectType type : available) {
            cumulative += weights.get(type);
            if (random < cumulative) return type;
        }
        return null;
    }

    private EffectType randomElement(Set<EffectType> set) {
        int size = set.size();
        int item = ThreadLocalRandom.current().nextInt(size);
        int i = 0;
        for (EffectType type : set) {
            if (i == item) return type;
            i++;
        }
        return null;
    }
}