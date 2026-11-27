package com.university.attendance.service;

import com.university.attendance.repository.SettingsRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** Reads and validates editable application settings. */
@Service
public class SettingsService {
    public static final String THRESHOLD = "thresholdPercent";
    public static final String LOCK_DAYS = "lockDays";
    public static final String LATE_COUNTS = "lateCounts";
    public static final String EXCUSED_COUNTS = "excusedCounts";

    private final SettingsRepository repository;

    public SettingsService(SettingsRepository repository) {
        this.repository = repository;
    }

    /** Returns the attendance threshold as a percentage. */
    public int thresholdPercent() {
        return integer(THRESHOLD, 75);
    }

    /** Returns the attendance threshold as a fraction. */
    public double threshold() {
        return thresholdPercent() / 100.0;
    }

    /** Returns the number of days after which records become locked. */
    public int lockDays() {
        return integer(LOCK_DAYS, 14);
    }

    /** Returns whether LATE contributes to attendance. */
    public boolean lateCounts() {
        return bool(LATE_COUNTS, true);
    }

    /** Returns whether EXCUSED contributes to attendance. */
    public boolean excusedCounts() {
        return bool(EXCUSED_COUNTS, true);
    }

    /** Returns all settings for an admin table. */
    public Map<String, String> all() {
        Map<String, String> result = new LinkedHashMap<>();
        repository.findAll().forEach(setting -> result.put(setting.getKey(), setting.getValue()));
        return result;
    }

    /** Updates one setting after type validation. */
    public void update(String key, String value) {
        repository.setValue(key, validatedValue(key, value));
    }

    /** Validates every value before persisting any of them. */
    public void updateAll(Map<String, String> values) {
        Map<String, String> validated = new LinkedHashMap<>();
        values.forEach((key, value) -> validated.put(key, validatedValue(key, value)));
        repository.setValues(validated);
    }

    private static String validatedValue(String key, String value) {
        if (value == null) {
            throw new IllegalArgumentException("Value is required for " + key + ".");
        }
        if (THRESHOLD.equals(key) || LOCK_DAYS.equals(key)) {
            int parsed;
            try {
                parsed = Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Value must be a whole number for " + key + ".");
            }
            if (parsed < 1 || parsed > 100) {
                throw new IllegalArgumentException("Value must be between 1 and 100.");
            }
        } else if (LATE_COUNTS.equals(key) || EXCUSED_COUNTS.equals(key)) {
            if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                throw new IllegalArgumentException("Value must be true or false.");
            }
        } else {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        return value;
    }

    private int integer(String key, int fallback) {
        return repository.value(key).map(value -> {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }).orElse(fallback);
    }

    private boolean bool(String key, boolean fallback) {
        return repository.value(key).map(Boolean::parseBoolean).orElse(fallback);
    }
}
