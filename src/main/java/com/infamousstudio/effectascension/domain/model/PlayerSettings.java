package com.infamousstudio.effectascension.domain.model;

/**
 * Per-player settings (HUD toggles, etc.)
 */
public class PlayerSettings {
    private boolean hudEnabled = true;
    private boolean bossBarEnabled = true;
    private boolean actionBarEnabled = true;

    public boolean isHudEnabled() { return hudEnabled; }
    public void setHudEnabled(boolean hudEnabled) { this.hudEnabled = hudEnabled; }

    public boolean isBossBarEnabled() { return bossBarEnabled; }
    public void setBossBarEnabled(boolean bossBarEnabled) { this.bossBarEnabled = bossBarEnabled; }

    public boolean isActionBarEnabled() { return actionBarEnabled; }
    public void setActionBarEnabled(boolean actionBarEnabled) { this.actionBarEnabled = actionBarEnabled; }
}