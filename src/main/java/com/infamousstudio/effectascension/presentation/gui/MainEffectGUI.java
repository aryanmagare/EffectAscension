package com.infamousstudio.effectascension.presentation.gui;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class MainEffectGUI extends AbstractPaginatedGUI {

    private final PlayerProfileService profileService;
    private final Map<EffectType, Material> effectIcons = new HashMap<>();

    public MainEffectGUI(JavaPlugin plugin, Player player, PlayerProfileService profileService) {
        super(plugin, player);
        this.profileService = profileService;
        initEffectIcons();
    }

    private void initEffectIcons() {
        effectIcons.put(EffectType.SPEED, Material.SUGAR);
        effectIcons.put(EffectType.STRENGTH, Material.BLAZE_POWDER);
        effectIcons.put(EffectType.REGENERATION, Material.GHAST_TEAR);
        effectIcons.put(EffectType.RESISTANCE, Material.IRON_CHESTPLATE);
        effectIcons.put(EffectType.HASTE, Material.GOLDEN_PICKAXE);
        effectIcons.put(EffectType.FIRE_RESISTANCE, Material.MAGMA_CREAM);
        effectIcons.put(EffectType.JUMP_BOOST, Material.RABBIT_FOOT);
        effectIcons.put(EffectType.NIGHT_VISION, Material.GOLDEN_CARROT);
        effectIcons.put(EffectType.WATER_BREATHING, Material.PUFFERFISH);
        effectIcons.put(EffectType.DOLPHINS_GRACE, Material.HEART_OF_THE_SEA);
        effectIcons.put(EffectType.WEAKNESS, Material.WOODEN_SWORD);
        effectIcons.put(EffectType.SLOWNESS, Material.COBWEB);
        effectIcons.put(EffectType.POISON, Material.SPIDER_EYE);
        effectIcons.put(EffectType.BLINDNESS, Material.INK_SAC);
        effectIcons.put(EffectType.HUNGER, Material.ROTTEN_FLESH);
        effectIcons.put(EffectType.MINING_FATIGUE, Material.STONE_PICKAXE);
        effectIcons.put(EffectType.NAUSEA, Material.POISONOUS_POTATO);
        effectIcons.put(EffectType.WITHER, Material.WITHER_SKELETON_SKULL);
    }

    @Override
    protected void buildPages() {
        PlayerProfile profile = profileService.getCached(player.getUniqueId());
        if (profile == null) return;

        Inventory page = createPage();
        int slot = 0;

        // Positive section
        page.setItem(slot++, createItem(Material.LIME_STAINED_GLASS_PANE, "<green>── Positives ──</green>"));
        for (EffectType effect : profile.getPositiveEffects().keySet()) {
            if (slot >= getSize() - 9) break;
            Material icon = effectIcons.getOrDefault(effect, Material.POTION);
            int amp = profile.getPositiveAmplifier(effect);
            String level = (amp > 0) ? " (Level " + (amp + 1) + ")" : "";
            page.setItem(slot++, createItem(icon,
                    "<green>" + format(effect.name()) + level + "</green>",
                    "<gray>Amplifier: " + amp + "</gray>",
                    "<green>Active</green>"));
        }

        // Spacer
        if (slot < getSize() - 9) {
            page.setItem(slot++, createItem(Material.GRAY_STAINED_GLASS_PANE, " "));
        }

        // Negative section
        page.setItem(slot++, createItem(Material.RED_STAINED_GLASS_PANE, "<red>── Negatives ──</red>"));
        for (EffectType effect : profile.getNegativeEffects().keySet()) {
            if (slot >= getSize() - 9) break;
            Material icon = effectIcons.getOrDefault(effect, Material.POTION);
            int amp = profile.getNegativeAmplifier(effect);
            String level = (amp > 0) ? " (Level " + (amp + 1) + ")" : "";
            page.setItem(slot++, createItem(icon,
                    "<red>" + format(effect.name()) + level + "</red>",
                    "<gray>Amplifier: " + amp + "</gray>",
                    "<red>Active</red>"));
        }

        // Stats item
        page.setItem(CLOSE_SLOT, createItem(Material.PLAYER_HEAD,
                "<aqua>Your Stats</aqua>",
                "<gray>Kills: " + profile.getStatistics().getKills() + "</gray>",
                "<gray>Deaths: " + profile.getStatistics().getDeaths() + "</gray>",
                "<gold>Streak: " + profile.getStatistics().getCurrentKillStreak() + "</gold>"));
    }

    @Override
    protected String getTitle() {
        return "<gold>⚔ Your Effects</gold>";
    }

    @Override
    protected int getSize() {
        return 54;
    }

    @Override
    protected void handleClick(int slot, ItemStack clicked, Player player) {
        // no action
    }

    private String format(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase().replace("_", " ");
    }
}