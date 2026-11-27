package com.university.attendance.service;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.HealthStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;

/** Pure attendance maths used by dashboards, warnings and tests. */
@Service
public class CalculatorService {
    private final SettingsService settings;

    public CalculatorService(SettingsService settings) {
        this.settings = settings;
    }

    /** Returns the attendance percentage for a collection of records. */
    public double percentage(Collection<AttendanceRecord> records) {
        if (records.isEmpty()) {
            return 100.0;
        }
        long attended = records.stream()
                .filter(record -> record.getStatus().countsAsPresent(settings.lateCounts(), settings.excusedCounts()))
                .count();
        return attended * 100.0 / records.size();
    }

    /** Counts records that currently contribute to the percentage. */
    public long attendedCount(Collection<AttendanceRecord> records) {
        return records.stream()
                .filter(record -> record.getStatus().countsAsPresent(settings.lateCounts(), settings.excusedCounts()))
                .count();
    }

    /** Returns how many future classes may be missed while staying at or above threshold. */
    public int safeSkip(int attended, int total) {
        if (total <= 0) {
            return 0;
        }
        double threshold = settings.threshold();
        if (threshold >= 1.0) {
            return 0;
        }
        double allowed = attended / threshold - total;
        return Math.max(0, (int) Math.floor(allowed + 1e-9));
    }

    /** Returns consecutive attended classes required to recover to threshold. */
    public int recovery(int attended, int total) {
        if (total <= 0) {
            return 0;
        }
        double threshold = settings.threshold();
        double gap = threshold * total - attended;
        if (gap <= 0 || threshold >= 1.0) {
            return 0;
        }
        return (int) Math.ceil(gap / (1.0 - threshold) - 1e-9);
    }

    /** Classifies a percentage as safe, at risk or low. */
    public HealthStatus status(double percentage) {
        double threshold = settings.thresholdPercent();
        if (percentage >= threshold) {
            return HealthStatus.SAFE;
        }
        if (percentage >= threshold - 5.0) {
            return HealthStatus.AT_RISK;
        }
        return HealthStatus.LOW;
    }
}
