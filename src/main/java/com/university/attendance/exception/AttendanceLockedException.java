package com.university.attendance.exception;

/** Thrown when a teacher tries to change a record outside the editable lock window. */
public class AttendanceLockedException extends Exception {
    public AttendanceLockedException(String message) {
        super(message);
    }
}
