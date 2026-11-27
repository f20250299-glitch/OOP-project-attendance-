package com.university.attendance.model;

/** Attendance states with configurable present-counting behaviour. */
public enum AttendanceStatus {
    PRESENT(true),
    ABSENT(false),
    LATE(true),
    EXCUSED(true);

    private final boolean defaultCountsAsPresent;

    AttendanceStatus(boolean defaultCountsAsPresent) {
        this.defaultCountsAsPresent = defaultCountsAsPresent;
    }

    /**
     * Indicates whether this status contributes to the attendance percentage.
     *
     * @param lateCounts whether LATE is configured to count as present
     * @param excusedCounts whether EXCUSED is configured to count as present
     * @return true when the status contributes to attendance
     */
    public boolean countsAsPresent(boolean lateCounts, boolean excusedCounts) {
        return switch (this) {
            case PRESENT -> true;
            case ABSENT -> false;
            case LATE -> lateCounts && defaultCountsAsPresent;
            case EXCUSED -> excusedCounts && defaultCountsAsPresent;
        };
    }

    /** Returns a human-readable label for badges and exports. */
    public String displayName() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
