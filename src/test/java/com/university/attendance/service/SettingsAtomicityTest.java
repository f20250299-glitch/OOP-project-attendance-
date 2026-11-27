package com.university.attendance.service;

import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.SettingsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsAtomicityTest {
    @Test
    void invalidValueLeavesEarlierValuesUnchanged(@TempDir Path dir) {
        DataStore store = new DataStore(dir);
        store.initialize();
        SettingsRepository repository = new SettingsRepository(store);
        repository.setValue(SettingsService.THRESHOLD, "75");
        repository.setValue(SettingsService.LOCK_DAYS, "14");
        SettingsService settings = new SettingsService(repository);

        Map<String, String> invalid = new LinkedHashMap<>();
        invalid.put(SettingsService.THRESHOLD, "80");
        invalid.put(SettingsService.LOCK_DAYS, "not-a-number");
        assertThrows(IllegalArgumentException.class, () -> settings.updateAll(invalid));

        assertEquals("75", repository.value(SettingsService.THRESHOLD).orElseThrow());
        assertEquals("14", repository.value(SettingsService.LOCK_DAYS).orElseThrow());
    }

    @Test
    void validBatchPersistsEveryValue(@TempDir Path dir) {
        DataStore store = new DataStore(dir);
        store.initialize();
        SettingsRepository repository = new SettingsRepository(store);
        SettingsService settings = new SettingsService(repository);

        Map<String, String> values = new LinkedHashMap<>();
        values.put(SettingsService.THRESHOLD, "80");
        values.put(SettingsService.LOCK_DAYS, "21");
        values.put(SettingsService.LATE_COUNTS, "false");
        settings.updateAll(values);

        assertEquals(80, settings.thresholdPercent());
        assertEquals(21, settings.lockDays());
        assertTrue(!settings.lateCounts());
    }
}
