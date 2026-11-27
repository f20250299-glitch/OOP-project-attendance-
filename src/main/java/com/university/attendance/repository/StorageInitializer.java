package com.university.attendance.repository;

import com.university.attendance.util.AppLogger;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/** Runs seed creation and the startup backup after storage is initialised. */
@Component
public class StorageInitializer {
    private final DataStore store;
    private final DataSeeder seeder;
    private final BackupService backups;

    public StorageInitializer(DataStore store, DataSeeder seeder, BackupService backups) {
        this.store = store;
        this.seeder = seeder;
        this.backups = backups;
    }

    /** Seeds first-run data and creates a startup backup. */
    @PostConstruct
    public void start() {
        AppLogger.configure(store.dataDirectory());
        seeder.seedIfEmpty();
        backups.backupNow();
    }
}
