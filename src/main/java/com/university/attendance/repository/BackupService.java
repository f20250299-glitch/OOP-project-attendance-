package com.university.attendance.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Creates daily CSV backups and admin-downloadable zip archives. */
@Component
public class BackupService {
    private static final int KEEP = 14;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final DataStore store;
    private final ScheduledExecutorService scheduler;

    public BackupService(DataStore store) {
        this.store = store;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "csv-backup");
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Starts the daily backup schedule. */
    @PostConstruct
    public void start() {
        scheduler.scheduleAtFixedRate(this::safeBackup, 24, 24, TimeUnit.HOURS);
    }

    /** Stops the backup scheduler on shutdown. */
    @PreDestroy
    public void stop() {
        scheduler.shutdownNow();
    }

    /** Copies all CSV files into a timestamped backup folder. */
    public Path backupNow() {
        Path backupRoot = store.dataDirectory().resolve("backups");
        try {
            Files.createDirectories(backupRoot);
            Path folder = backupRoot.resolve(LocalDateTime.now().format(STAMP));
            Files.createDirectories(folder);
            for (CsvFile file : CsvFile.values()) {
                Files.copy(store.pathOf(file), folder.resolve(file.fileName()),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            prune(backupRoot);
            return folder;
        } catch (IOException ex) {
            throw new com.university.attendance.exception.StorageException("Backup failed.", ex);
        }
    }

    /** Writes all CSV files into a zip stream for an admin download. */
    public void createZip(OutputStream output) {
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (CsvFile file : CsvFile.values()) {
                zip.putNextEntry(new ZipEntry(file.fileName()));
                Files.copy(store.pathOf(file), zip);
                zip.closeEntry();
            }
        } catch (IOException ex) {
            throw new com.university.attendance.exception.StorageException("Zip backup failed.", ex);
        }
    }

    private void safeBackup() {
        try {
            backupNow();
        } catch (RuntimeException ignored) {
            // A failed scheduled backup must not stop the application.
        }
    }

    private void prune(Path backupRoot) throws IOException {
        try (var stream = Files.list(backupRoot)) {
            List<Path> folders = stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing((Path path) -> path.getFileName().toString()).reversed())
                    .toList();
            for (Path folder : folders.subList(Math.min(KEEP, folders.size()), folders.size())) {
                try (var files = Files.walk(folder)) {
                    files.sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                            // Best-effort cleanup of an old backup.
                        }
                    });
                }
            }
        }
    }
}
