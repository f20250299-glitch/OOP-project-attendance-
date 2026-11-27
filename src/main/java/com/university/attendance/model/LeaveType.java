package com.university.attendance.model;

/** Types of authorised absence recorded by an administrator. */
public enum LeaveType {
    EXCUSED,
    MEDICAL,
    OFFICIAL_DUTY;

    /** Returns the attendance status persisted for this leave. */
    public AttendanceStatus attendanceStatus() {
        return AttendanceStatus.EXCUSED;
    }

    /** Returns a human-readable label. */
    public String displayName() {
        return name().replace('_', ' ');
    }
}
