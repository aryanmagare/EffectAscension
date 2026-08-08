package com.infamousstudio.effectascension.infrastructure.scheduler;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class BukkitScheldulerAdapter {
    private final JavaPlugin plugin;

    public BukkitScheldulerAdapter(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public BukkitTask runTaskTimer(Runnable task, long delay, long period) {
        return plugin.getServer().getScheduler().runTaskTimer(plugin, task, delay, period);
    }

    public BukkitTask runTaskAsync(Runnable task) {
        return plugin.getServer().getScheduler().runTaskAsynchronously(plugin, task);
    }

    public void runTask(Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, task);
    }
}