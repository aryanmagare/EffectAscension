package com.infamousstudio.effectascension.presentation.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Base class for paginated GUIs.
 * Handles pages, navigation, and click events.
 */
public abstract class AbstractPaginatedGUI implements InventoryHolder, Listener {

    protected final JavaPlugin plugin;
    protected final Player player;
    protected final MiniMessage miniMessage = MiniMessage.miniMessage();
    protected final Map<Integer, Inventory> pages = new HashMap<>();
    protected int currentPage = 0;
    protected Inventory currentInventory;

    // Navigation slots (fixed)
    protected static final int PREV_PAGE_SLOT = 45;
    protected static final int NEXT_PAGE_SLOT = 53;
    protected static final int CLOSE_SLOT = 49;

    public AbstractPaginatedGUI(JavaPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Build all pages. Called once on creation.
     */
    protected abstract void buildPages();

    /**
     * Get the title for the GUI (supports MiniMessage).
     */
    protected abstract String getTitle();

    /**
     * Get the size of each page.
     */
    protected abstract int getSize();

    /**
     * Handle a click on a non-navigation item.
     */
    protected abstract void handleClick(int slot, ItemStack clicked, Player player);

    /**
     * Open the GUI for the player.
     */
    public void open() {
        buildPages();
        showPage(0);
    }

    /**
     * Show a specific page.
     */
    protected void showPage(int page) {
        if (!pages.containsKey(page)) return;

        currentPage = page;
        currentInventory = pages.get(page);

        // Add navigation items
        if (pages.size() > 1) {
            if (page > 0) {
                currentInventory.setItem(PREV_PAGE_SLOT, createNavItem(Material.ARROW, "<yellow>← Previous Page</yellow>"));
            }
            if (page < pages.size() - 1) {
                currentInventory.setItem(NEXT_PAGE_SLOT, createNavItem(Material.ARROW, "<yellow>Next Page →</yellow>"));
            }
        }

        // Close button
        currentInventory.setItem(CLOSE_SLOT, createNavItem(Material.BARRIER, "<red>Close</red>"));

        player.openInventory(currentInventory);
    }

    /**
     * Create a new inventory page.
     */
    protected Inventory createPage() {
        int pageNum = pages.size();
        String title = convertTitle(getTitle());
        Inventory inv = Bukkit.createInventory(this, getSize(), title);
        pages.put(pageNum, inv);
        return inv;
    }

    /**
     * Create a navigation item.
     */
    protected ItemStack createNavItem(Material material, String miniMessageName) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(convertToLegacy(miniMessageName)));
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Create an item with name and lore.
     */
    protected ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(convertToLegacy(name)));
            List<Component> loreComponents = new ArrayList<>();
            for (String l : lore) {
                loreComponents.add(Component.text(convertToLegacy(l)));
            }
            meta.lore(loreComponents);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getHolder() != this) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player p)) return;
        if (!p.equals(player)) return;

        int slot = event.getRawSlot();
        if (slot >= event.getInventory().getSize()) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        // Navigation
        if (slot == PREV_PAGE_SLOT && currentPage > 0) {
            showPage(currentPage - 1);
            return;
        }
        if (slot == NEXT_PAGE_SLOT && currentPage < pages.size() - 1) {
            showPage(currentPage + 1);
            return;
        }
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        // Delegate to child class
        handleClick(slot, clicked, p);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() == this) {
            InventoryCloseEvent.getHandlerList().unregister(this);
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return currentInventory;
    }

    // MiniMessage to legacy converter for ItemMeta
    private String convertToLegacy(String mini) {
        return mini
                .replace("<black>", "§0").replace("<dark_blue>", "§1").replace("<dark_green>", "§2")
                .replace("<dark_aqua>", "§3").replace("<dark_red>", "§4").replace("<dark_purple>", "§5")
                .replace("<gold>", "§6").replace("<gray>", "§7").replace("<dark_gray>", "§8")
                .replace("<blue>", "§9").replace("<green>", "§a").replace("<aqua>", "§b")
                .replace("<red>", "§c").replace("<light_purple>", "§d").replace("<yellow>", "§e")
                .replace("<white>", "§f").replace("<bold>", "§l").replace("<italic>", "§o")
                .replace("<underlined>", "§n").replace("<strikethrough>", "§m").replace("<obfuscated>", "§k")
                .replace("<reset>", "§r")
                .replaceAll("</[a-z_]+>", "").replaceAll("<[a-z_]+>", "");
    }

    private String convertTitle(String mini) {
        return convertToLegacy(mini);
    }
}