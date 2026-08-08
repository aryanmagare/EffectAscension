package com.infamousstudio.effectascension.domain.model;

/**
 * Mutable statistics for a player profile.
 */
public class PlayerStatistics {
    private int kills;
    private int deaths;
    private int currentKillStreak;
    private int highestKillStreak;
    private int deathStreak;
    private int positiveEffectsEarned;
    private int negativeEffectsRemoved;
    private long playTimeTicks;

    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }
    public void incrementKills() { this.kills++; }

    public int getDeaths() { return deaths; }
    public void setDeaths(int deaths) { this.deaths = deaths; }
    public void incrementDeaths() { this.deaths++; }

    public int getCurrentKillStreak() { return currentKillStreak; }
    public void setCurrentKillStreak(int currentKillStreak) { this.currentKillStreak = currentKillStreak; }

    public int getHighestKillStreak() { return highestKillStreak; }
    public void setHighestKillStreak(int highestKillStreak) { this.highestKillStreak = highestKillStreak; }

    public int getPositiveEffectsEarned() { return positiveEffectsEarned; }
    public void incrementPositiveEffectsEarned() { this.positiveEffectsEarned++; }

    public int getNegativeEffectsRemoved() { return negativeEffectsRemoved; }
    public void incrementNegativeEffectsRemoved() { this.negativeEffectsRemoved++; }

    public int getDeathStreak() { return deathStreak; }
    public void setDeathStreak(int deathStreak) { this.deathStreak = deathStreak; }

    public long getPlayTimeTicks() { return playTimeTicks; }
    public void setPlayTimeTicks(long playTimeTicks) { this.playTimeTicks = playTimeTicks; }
    public void addPlayTimeTicks(long ticks) { this.playTimeTicks += ticks; }
    public void incrementDeathStreak() { this.deathStreak++; }


    /**
     * Resets the kill streak to zero (on death).
     */
    public void resetKillStreak() {
        this.currentKillStreak = 0;
    }

    public void resetDeathStreak() { this.deathStreak = 0; }

    /**
     * Updates the kill streak on kill, and highest if new record.
     */
    public void progressKillStreak() {
        this.currentKillStreak++;
        if (this.currentKillStreak > this.highestKillStreak) {
            this.highestKillStreak = this.currentKillStreak;
        }
    }
}