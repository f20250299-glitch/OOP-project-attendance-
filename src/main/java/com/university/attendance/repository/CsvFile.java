package com.university.attendance.repository;

import java.util.Arrays;
import java.util.List;

/** CSV file definitions with stable header order. */
public enum CsvFile {
    USERS("users.csv", "id", "username", "passwordHash", "fullName", "email", "role",
            "active", "mustChangePassword", "department", "studentCode"),
    COURSES("courses.csv", "id", "code", "name", "credits", "teacherId", "active"),
    ENROLLMENTS("enrollments.csv", "studentId", "courseId"),
    SESSIONS("sessions.csv", "id", "courseId", "sessionDate", "startsAt", "expiresAt",
            "currentToken", "previousToken", "tokenIssuedAt", "code", "createdBy", "active"),
    ATTENDANCE("attendance.csv", "id", "studentId", "courseId", "sessionDate", "status",
            "markedBy", "markedAt", "source", "reason"),
    LEAVES("leaves.csv", "id", "studentId", "courseId", "startDate", "endDate",
            "leaveType", "reason", "createdBy", "attendanceRecordIds"),
    AUDIT("audit.csv", "id", "actorId", "action", "entity", "entityId",
            "oldValue", "newValue", "reason", "timestamp"),
    SETTINGS("settings.csv", "key", "value");

    private final String fileName;
    private final List<String> headers;

    CsvFile(String fileName, String... headers) {
        this.fileName = fileName;
        this.headers = Arrays.asList(headers);
    }

    public String fileName() {
        return fileName;
    }

    public List<String> headers() {
        return headers;
    }

    /** Finds a definition by file name. */
    public static CsvFile fromFileName(String name) {
        return Arrays.stream(values())
                .filter(file -> file.fileName.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown CSV file: " + name));
    }
}
