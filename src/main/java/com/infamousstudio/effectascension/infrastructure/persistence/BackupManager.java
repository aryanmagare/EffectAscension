package com.infamousstudio.effectascension.infrastructure.persistence;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Handles automatic and manual backups of player data.
 * Creates timestamped zip archives and cleans up old backups.
 */
public class BackupManager {

    private final JavaPlugin plugin;
    private final Logger logger;
    private final Path dataFolder;
    private final Path backupFolder;
    private final int maxBackups;

    public BackupManager(JavaPlugin plugin, int maxBackups) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.dataFolder = plugin.getDataFolder().toPath().resolve("players");
        this.backupFolder = plugin.getDataFolder().toPath().resolve("backups");
        this.maxBackups = maxBackups;
    }

    /**
     * Creates a backup of all player JSON files.
     * Called on server startup and via admin command.
     */
    public void createBackup() {
        try {
            Files.createDirectories(backupFolder);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            Path zipFile = backupFolder.resolve("backup_" + timestamp + ".zip");

            try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {
                if (Files.exists(dataFolder)) {
                    Files.walk(dataFolder)
                            .filter(Files::isRegularFile)
                            .filter(path -> path.toString().endsWith(".json"))
                            .forEach(path -> {
                                try {
                                    String entryName = dataFolder.relativize(path).toString();
                                    zos.putNextEntry(new ZipEntry(entryName));
                                    Files.copy(path, zos);
                                    zos.closeEntry();
                                } catch (IOException e) {
                                    logger.log(Level.WARNING, "Failed to backup file: " + path, e);
                                }
                            });
                }
            }

            logger.info("Backup created: " + zipFile.getFileName());

            // Cleanup old backups
            cleanupOldBackups();

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to create backup", e);
        }
    }

    /**
     * Removes oldest backups if exceeding maxBackups limit.
     */
    private void cleanupOldBackups() {
        try {
            if (!Files.exists(backupFolder)) return;

            var backups = Files.list(backupFolder)
                    .filter(path -> path.toString().endsWith(".zip"))
                    .sorted(Comparator.comparingLong(path -> {
                        try {
                            return Files.getLastModifiedTime(path).toMillis();
                        } catch (IOException e) {
                            return 0;
                        }
                    }))
                    .toList();

            if (backups.size() > maxBackups) {
                int toDelete = backups.size() - maxBackups;
                for (int i = 0; i < toDelete; i++) {
                    Files.deleteIfExists(backups.get(i));
                    logger.info("Deleted old backup: " + backups.get(i).getFileName());
                }
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Failed to cleanup old backups", e);
        }
    }

    /**
     * Returns the backup folder path for admin commands.
     */
    public Path getBackupFolder() {
        return backupFolder;
    }
}