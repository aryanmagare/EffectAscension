package com.infamousstudio.effectascension.presentation.gui;

import com.infamousstudio.effectascension.application.service.PlayerProfileService;
import com.infamousstudio.effectascension.domain.model.EffectType;
import com.infamousstudio.effectascension.domain.model.PlayerProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class PlayerProfileGUI extends AbstractPaginatedGUI {

    private final PlayerProfileService profileService;
    private final UUID targetUuid;
    private final String targetName;
    private final Map<EffectType, Material> effectIcons = new HashMap<>();

    public PlayerProfileGUI(JavaPlugin plugin, Player viewer, UUID targetUuid, String targetName,
                            PlayerProfileService profileService) {
        super(plugin, viewer);
        this.profileService = profileService;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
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
        PlayerProfile profile = profileService.getCached(targetUuid);
        if (profile == null) return;

        Inventory page = createPage();
        int slot = 0;

        // Player head
        page.setItem(slot++, createHeadItem(targetName,
                "<gold>" + targetName + "</gold>",
                "<gray>K: " + profile.getStatistics().getKills() +
                        " | D: " + profile.getStatistics().getDeaths() +
                        " | S: " + profile.getStatistics().getCurrentKillStreak() + "</gray>"));

        // Positives
        page.setItem(slot++, createItem(Material.LIME_STAINED_GLASS_PANE, "<green>── Positives ──</green>"));
        for (EffectType e : profile.getPositiveEffects().keySet()) {
            if (slot >= getSize() - 9) break;
            int amp = profile.getPositiveAmplifier(e);
            String level = (amp > 0) ? " (Lv" + (amp+1) + ")" : "";
            page.setItem(slot++, createItem(effectIcons.getOrDefault(e, Material.POTION),
                    "<green>" + format(e.name()) + level + "</green>"));
        }

        // Negatives
        page.setItem(slot++, createItem(Material.RED_STAINED_GLASS_PANE, "<red>── Negatives ──</red>"));
        for (EffectType e : profile.getNegativeEffects().keySet()) {
            if (slot >= getSize() - 9) break;
            int amp = profile.getNegativeAmplifier(e);
            String level = (amp > 0) ? " (Lv" + (amp+1) + ")" : "";
            page.setItem(slot++, createItem(effectIcons.getOrDefault(e, Material.POTION),
                    "<red>" + format(e.name()) + level + "</red>"));
        }
    }

    @Override
    protected String getTitle() {
        return "<gold>" + targetName + "'s Profile</gold>";
    }

    @Override
    protected int getSize() {
        return 54;
    }

    @Override
    protected void handleClick(int slot, ItemStack clicked, Player player) {
        // display only
    }

    private ItemStack createHeadItem(String playerName, String name, String lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        org.bukkit.inventory.meta.SkullMeta meta = (org.bukkit.inventory.meta.SkullMeta) head.getItemMeta();
        if (meta != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
            meta.setOwningPlayer(offlinePlayer);
            meta.displayName(Component.text(convertToLegacy(name)));
            meta.lore(List.of(Component.text(convertToLegacy(lore))));
            head.setItemMeta(meta);
        }
        return head;
    }

    private String convertToLegacy(String mini) {
        return mini
                .replace("<gold>", "§6").replace("<yellow>", "§e")
                .replace("<green>", "§a").replace("<red>", "§c")
                .replace("<gray>", "§7").replace("<aqua>", "§b")
                .replace("<dark_gray>", "§8")
                .replaceAll("<[^>]+>", "");
    }

    private String format(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase().replace("_", " ");
    }
}