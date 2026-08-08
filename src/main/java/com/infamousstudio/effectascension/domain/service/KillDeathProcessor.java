package com.infamousstudio.effectascension.domain.service;

import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;

import java.util.ArrayList;
import java.util.List;

public class KillDeathProcessor {

    private final EffectManager effectManager;
    private final int protectionThreshold;
    private final int[] streakMilestones;
    private final int[] streakBonusEffects;
    private static final int MAX_AMPLIFIER = 1;

    public KillDeathProcessor(EffectManager effectManager,
                              int protectionThreshold,
                              int[] streakMilestones,
                              int[] streakBonusEffects) {
        this.effectManager = effectManager;
        this.protectionThreshold = protectionThreshold;
        this.streakMilestones = streakMilestones;
        this.streakBonusEffects = streakBonusEffects;
    }

    public KillResult processKill(PlayerProfile killer) {
        KillResult result = new KillResult();

        // 1. Remove one random negative (if any)
        EffectType removedNegative = effectManager.removeRandomNegative(killer);
        if (removedNegative != null) {
            killer.getStatistics().incrementNegativeEffectsRemoved();
            result.setRemovedNegative(removedNegative);
        }

        // 2. Grant / upgrade a positive effect
        EffectType selected = effectManager.selectPositiveForKill(killer);
        if (selected != null) {
            if (killer.hasPositiveEffect(selected)) {
                // Upgrade
                int currentAmp = killer.getPositiveAmplifier(selected);
                if (currentAmp < MAX_AMPLIFIER) {
                    killer.addPositive(selected, currentAmp + 1);
                    result.setUpgradedPositive(selected, currentAmp + 1);
                }
            } else {
                // New effect (amplifier 0)
                killer.addPositive(selected, 0);
                killer.getStatistics().incrementPositiveEffectsEarned();
                result.setAddedPositive(selected);
            }
        }

        // 3. Stats
        killer.getStatistics().incrementKills();
        killer.getStatistics().progressKillStreak();
        killer.getStatistics().resetDeathStreak();

        // 4. Streak rewards
        int streak = killer.getStatistics().getCurrentKillStreak();
        for (int i = streakMilestones.length - 1; i >= 0; i--) {
            if (streak == streakMilestones[i]) {
                int bonusCount = streakBonusEffects[i];
                for (int j = 0; j < bonusCount; j++) {
                    EffectType bonus = effectManager.selectPositiveForKill(killer);
                    if (bonus != null) {
                        if (killer.hasPositiveEffect(bonus)) {
                            int amp = killer.getPositiveAmplifier(bonus);
                            if (amp < MAX_AMPLIFIER) {
                                killer.addPositive(bonus, amp + 1);
                                result.addBonusUpgrade(bonus, amp + 1);
                            }
                        } else {
                            killer.addPositive(bonus, 0);
                            result.addBonusPositive(bonus);
                        }
                    }
                }
                result.setStreakMilestone(streak);
                break;
            }
        }

        return result;
    }

    public DeathResult processDeath(PlayerProfile victim) {
        DeathResult result = new DeathResult();

        // 1. Remove one random positive
        EffectType removedPositive = effectManager.removeRandomPositive(victim);
        result.setRemovedPositive(removedPositive);

        // 2. If no positives left, add / upgrade a negative
        if (victim.getPositiveEffects().isEmpty()) {
            int deathStreak = victim.getStatistics().getDeathStreak();
            if (deathStreak >= protectionThreshold) {
                result.setProtected(true);
            } else {
                EffectType selected = effectManager.selectNegativeForDeath(victim);
                if (selected != null) {
                    if (victim.hasNegativeEffect(selected)) {
                        int currentAmp = victim.getNegativeAmplifier(selected);
                        if (currentAmp < MAX_AMPLIFIER) {
                            victim.addNegative(selected, currentAmp + 1);
                            result.setUpgradedNegative(selected, currentAmp + 1);
                        }
                    } else {
                        victim.addNegative(selected, 0);
                        result.setAddedNegative(selected);
                    }
                }
            }
        }

        // 3. Stats
        victim.getStatistics().incrementDeaths();
        victim.getStatistics().resetKillStreak();
        victim.getStatistics().incrementDeathStreak();

        return result;
    }

    // ─── Result DTOs ───

    public static class KillResult {
        private EffectType removedNegative;
        private EffectType addedPositive;
        private EffectType upgradedPositive;
        private int upgradedAmplifier;
        private final List<EffectType> bonusPositives = new ArrayList<>();
        private final List<EffectType> bonusUpgrades = new ArrayList<>();
        private int streakMilestone;

        public EffectType getRemovedNegative() { return removedNegative; }
        public void setRemovedNegative(EffectType e) { this.removedNegative = e; }

        public EffectType getAddedPositive() { return addedPositive; }
        public void setAddedPositive(EffectType e) { this.addedPositive = e; }

        public boolean isUpgrade() { return upgradedPositive != null; }
        public EffectType getUpgradedPositive() { return upgradedPositive; }
        public void setUpgradedPositive(EffectType type, int amp) {
            this.upgradedPositive = type;
            this.upgradedAmplifier = amp;
        }
        public int getUpgradedAmplifier() { return upgradedAmplifier; }

        public List<EffectType> getBonusPositives() { return bonusPositives; }
        public void addBonusPositive(EffectType e) { bonusPositives.add(e); }

        public List<EffectType> getBonusUpgrades() { return bonusUpgrades; }
        public void addBonusUpgrade(EffectType e, int amp) { bonusUpgrades.add(e); }

        public int getStreakMilestone() { return streakMilestone; }
        public void setStreakMilestone(int s) { this.streakMilestone = s; }
        public boolean hasStreakReward() { return streakMilestone > 0; }
    }

    public static class DeathResult {
        private EffectType removedPositive;
        private EffectType addedNegative;
        private EffectType upgradedNegative;
        private int upgradedAmplifier;
        private boolean isProtected;

        public EffectType getRemovedPositive() { return removedPositive; }
        public void setRemovedPositive(EffectType e) { this.removedPositive = e; }

        public EffectType getAddedNegative() { return addedNegative; }
        public void setAddedNegative(EffectType e) { this.addedNegative = e; }

        public boolean isUpgrade() { return upgradedNegative != null; }
        public EffectType getUpgradedNegative() { return upgradedNegative; }
        public void setUpgradedNegative(EffectType type, int amp) {
            this.upgradedNegative = type;
            this.upgradedAmplifier = amp;
        }
        public int getUpgradedAmplifier() { return upgradedAmplifier; }

        public boolean isProtected() { return isProtected; }
        public void setProtected(boolean p) { this.isProtected = p; }
    }
}