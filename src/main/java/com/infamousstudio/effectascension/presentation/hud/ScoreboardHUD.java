package com.infamousstudio.effectascension.presentation.hud;

import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

public class ScoreboardHUD {

    private final Player player;
    private final Scoreboard scoreboard;
    private final Objective objective;
    private boolean active = true;
    private String topKillerText = "";

    public ScoreboardHUD(Player player, String title) {
        this.player = player;
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        String cleanTitle = stripColorCodes(title);
        this.objective = scoreboard.registerNewObjective("effects", Criteria.DUMMY, cleanTitle);
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        player.setScoreboard(scoreboard);
    }

    public void setTopKillerText(String text) {
        this.topKillerText = text;
    }

    public void update(PlayerProfile profile, java.util.List<String> lineConfig) {
        if (!active) return;

        // Clear previous entries
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        int score = lineConfig.size();
        for (String line : lineConfig) {
            String processed = line;
            processed = processed.replace("<top_killer>", topKillerText.isEmpty() ? "§7Top Killer: None" : topKillerText);
            processed = replacePlaceholders(processed, profile);
            String plain = stripColorCodes(processed);
            if (plain.isEmpty()) {
                // Use an invisible color code for blank lines
                String entry = "§" + score + "§r";
                objective.getScore(entry).setScore(score);
            } else {
                String entry = "§" + (score % 16) + plain;
                if (entry.length() > 40) entry = entry.substring(0, 40);
                objective.getScore(entry).setScore(score);
            }
            score--;
        }
    }

    private String replacePlaceholders(String raw, PlayerProfile profile) {
        return raw
                .replace("<positives>", String.valueOf(profile.getPositiveEffects().size()))
                .replace("<negatives>", String.valueOf(profile.getNegativeEffects().size()))
                .replace("<kills>", String.valueOf(profile.getStatistics().getKills()))
                .replace("<deaths>", String.valueOf(profile.getStatistics().getDeaths()))
                .replace("<streak>", String.valueOf(profile.getStatistics().getCurrentKillStreak()))
                .replace("<best>", String.valueOf(profile.getStatistics().getHighestKillStreak()));
    }

    public void destroy() {
        active = false;
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    public boolean isActive() { return active; }

    // Quick MiniMessage to plain text (strips all tags)
    private String stripColorCodes(String mini) {
        return mini
                .replaceAll("<[^>]+>", "")
                .replace("§", "");
    }
}