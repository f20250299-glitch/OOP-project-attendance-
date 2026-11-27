package com.university.attendance.service;

import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.SettingsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the safe-skip and recovery formulas. */
class CalculatorServiceTest {
    @Test
    void safeSkipUsesFloorAndNeverGoesNegative(@TempDir Path dir) {
        CalculatorService calculator = calculator(dir);
        assertEquals(6, calculator.safeSkip(80, 100));
        assertEquals(0, calculator.safeSkip(70, 100));
        assertEquals(0, calculator.safeSkip(75, 100));
    }

    @Test
    void recoveryUsesCeiling(@TempDir Path dir) {
        CalculatorService calculator = calculator(dir);
        assertEquals(40, calculator.recovery(65, 100));
        assertEquals(4, calculator.recovery(74, 100));
        assertEquals(0, calculator.recovery(75, 100));
    }

    @Test
    void classifiesAtRiskWithinFivePercent(@TempDir Path dir) {
        CalculatorService calculator = calculator(dir);
        assertEquals(com.university.attendance.model.HealthStatus.SAFE, calculator.status(75));
        assertEquals(com.university.attendance.model.HealthStatus.AT_RISK, calculator.status(72));
        assertEquals(com.university.attendance.model.HealthStatus.LOW, calculator.status(69));
    }

    private CalculatorService calculator(Path dir) {
        DataStore store = new DataStore(dir);
        store.initialize();
        SettingsRepository repository = new SettingsRepository(store);
        repository.setValue(SettingsService.THRESHOLD, "75");
        return new CalculatorService(new SettingsService(repository));
    }
}
