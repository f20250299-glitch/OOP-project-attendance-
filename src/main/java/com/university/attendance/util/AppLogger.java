package com.university.attendance.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

/** Small append-only log file used alongside Spring logging. */
public final class AppLogger {
    private static Path logPath;

    private AppLogger() {
    }

    /** Configures the log destination during application startup. */
    public static void configure(Path dataDirectory) {
        try {
            Path logs = dataDirectory.resolve("logs");
            Files.createDirectories(logs);
            logPath = logs.resolve("audit-events.log");
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Appends a timestamped warning line. */
    public static void warn(String message) {
        write("WARN", message);
    }

    /** Appends a timestamped informational line. */
    public static void info(String message) {
        write("INFO", message);
    }

    private static void write(String level, String message) {
        if (logPath == null) {
            return;
        }
        String line = Instant.now() + " " + level + " " + message + System.lineSeparator();
        try {
            Files.writeString(logPath, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // Logging must never break a user action.
        }
    }
}
