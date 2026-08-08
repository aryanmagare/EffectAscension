package com.infamousstudio.effectascension;

import com.infamousstudio.effectascension.application.command.*;
import com.infamousstudio.effectascension.application.service.*;
import com.infamousstudio.effectascension.domain.repository.PlayerRepository;
import com.infamousstudio.effectascension.domain.service.EffectManager;
import com.infamousstudio.effectascension.domain.service.KillDeathProcessor;
import com.infamousstudio.effectascension.infrastructure.adventure.AdventureManager;
import com.infamousstudio.effectascension.infrastructure.config.*;
import com.infamousstudio.effectascension.infrastructure.persistence.*;
import com.infamousstudio.effectascension.infrastructure.scheduler.BukkitSchedulerAdapter;
import com.infamousstudio.effectascension.presentation.hud.TopPlayerHUD;
import com.infamousstudio.effectascension.presentation.listener.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.atomic.AtomicReference;

public final class EffectAscensionPlugin extends JavaPlugin {

    private PlayerProfileService profileService;
    private BukkitSchedulerAdapter scheduler;
    private AdventureManager adventureManager;
    private KillDeathProcessor killDeathProcessor;
    private MessagesConfig messagesConfig;
    private EffectsConfig effectsConfig;
    private GUIService guiService;
    private PlayTimeTracker playTimeTracker;
    private BackupManager backupManager;
    private TopPlayerHUD topPlayerHUD;

    @Override
    public void onEnable() {
        // ─── Configs ───
        MainConfig mainConfig = new MainConfig(this);
        effectsConfig = new EffectsConfig(this);
        messagesConfig = new MessagesConfig(this);
        HudConfig hudConfig = new HudConfig(this);
        SettingsConfig settingsConfig = new SettingsConfig(this);
        ProtectionConfig protectionConfig = new ProtectionConfig(this);

        // ─── Migration ───
        PlayerStorageMigrator migrator = new PlayerStorageMigrator(this);
        migrator.migrateAll();

        // ─── Backup ───
        backupManager = new BackupManager(this, mainConfig.getMaxBackups());
        if (mainConfig.isBackupOnStart()) {
            backupManager.createBackup();
        }

        // ─── Infrastructure ───
        PlayerRepository repository = new JsonPlayerStorage(this);
        scheduler = new BukkitSchedulerAdapter(this);
        adventureManager = new AdventureManager();

        // ─── Domain services ───
        EffectManager effectManager = new EffectManager(
                effectsConfig.getPositiveWeights(),
                effectsConfig.getNegativeWeights()
        );
        killDeathProcessor = new KillDeathProcessor(
                effectManager,
                mainConfig.getDeathStreakProtectionThreshold(),
                mainConfig.getStreakMilestones(),
                mainConfig.getStreakBonusEffects()
        );
        AtomicReference<EffectManager> effectManagerRef = new AtomicReference<>(effectManager);

        // ─── Application services ───
        profileService = new PlayerProfileService(repository, this);
        EffectSyncService syncService = new EffectSyncService(profileService, this);
        playTimeTracker = new PlayTimeTracker(profileService, this);

        // IMPORTANT: topPlayerHUD must be created before HUDService
        topPlayerHUD = new TopPlayerHUD(profileService);

        HUDService hudService = new HUDService(profileService, hudConfig, this, topPlayerHUD);
        guiService = new GUIService(this, profileService);

        // ─── Listeners ───
        getServer().getPluginManager().registerEvents(
                new PlayerJoinListener(profileService, syncService, hudService, messagesConfig, getLogger(), playTimeTracker), this);
        getServer().getPluginManager().registerEvents(
                new PlayerQuitListener(profileService, hudService, playTimeTracker), this);
        getServer().getPluginManager().registerEvents(
                new DeathListener(profileService, killDeathProcessor, syncService, hudService,
                        messagesConfig, getLogger(), mainConfig.isDebug()), this);
        getServer().getPluginManager().registerEvents(
                new RespawnListener(syncService, hudService), this);
        getServer().getPluginManager().registerEvents(new MilkPreventionListener(), this);

        // ─── Commands ───
        EffectCommand effectCommand = new EffectCommand(messagesConfig);

        effectCommand.registerSub("gui", new EffectCommand.SubCommand() {
            @Override public void execute(CommandSender sender, String[] args) {
                if (!(sender instanceof Player player)) { sender.sendMessage(messagesConfig.get("command.player_only")); return; }
                guiService.openMainGUI(player);
            }
            @Override public String getPermission() { return "effectascension.use"; }
        });

        effectCommand.registerSub("admin", new EffectCommand.SubCommand() {
            @Override public void execute(CommandSender sender, String[] args) {
                if (!(sender instanceof Player player)) { sender.sendMessage(messagesConfig.get("command.player_only")); return; }
                guiService.openAdminGUI(player);
            }
            @Override public String getPermission() { return "effectascension.admin"; }
        });

        effectCommand.registerSub("reload", new ReloadSubCommand(mainConfig, effectsConfig,
                messagesConfig, hudConfig, newManager -> {
            effectManagerRef.set(newManager);
            try {
                var field = KillDeathProcessor.class.getDeclaredField("effectManager");
                field.setAccessible(true);
                field.set(killDeathProcessor, newManager);
            } catch (Exception e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Failed to update EffectManager", e);
            }
        }));

        effectCommand.registerSub("inspect", new InspectSubCommand(profileService, messagesConfig));
        effectCommand.registerSub("history", new HistorySubCommand(profileService, messagesConfig));
        effectCommand.registerSub("about", new AboutSubCommand(messagesConfig));

        getCommand("effects").setExecutor(effectCommand);

        // ─── Schedulers ───
        scheduler.runTaskTimer(() -> profileService.saveAllDirty(),
                mainConfig.getSaveIntervalTicks(), mainConfig.getSaveIntervalTicks());
        scheduler.runTaskTimer(() -> playTimeTracker.saveAllOnline(),
                mainConfig.getPlaytimeSaveIntervalTicks(), mainConfig.getPlaytimeSaveIntervalTicks());
        if (mainConfig.isTopPlayerEnabled()) {
            scheduler.runTaskTimer(() -> topPlayerHUD.update(),
                    mainConfig.getTopPlayerUpdateInterval(), mainConfig.getTopPlayerUpdateInterval());
        }

        getLogger().info("Effect Ascension v3.0 enabled!");
    }

    @Override
    public void onDisable() {
        if (playTimeTracker != null) playTimeTracker.saveAllOnline();
        if (profileService != null) profileService.saveAllDirty();
        if (adventureManager != null) adventureManager.close();
        getLogger().info("Effect Ascension v3.0 disabled.");
    }
}