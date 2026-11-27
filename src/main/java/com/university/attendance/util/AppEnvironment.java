package com.university.attendance.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Central source for timezone, public URL and current time. */
@Component
public class AppEnvironment {
    private final ZoneId zoneId;
    private final String baseUrl;

    public AppEnvironment(@Value("${APP_TIMEZONE:Asia/Dubai}") String timezone,
                          @Value("${APP_BASE_URL:http://localhost:8080}") String baseUrl) {
        this.zoneId = ZoneId.of(timezone);
        this.baseUrl = stripTrailingSlash(baseUrl);
    }

    /** Returns the configured application timezone. */
    public ZoneId zoneId() {
        return zoneId;
    }

    /** Returns the public base URL used inside QR codes. */
    public String baseUrl() {
        return baseUrl;
    }

    /** Returns today's date in the configured timezone. */
    public LocalDate today() {
        return LocalDate.now(zoneId);
    }

    /** Returns the current instant. */
    public Instant now() {
        return Instant.now();
    }

    private static String stripTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
