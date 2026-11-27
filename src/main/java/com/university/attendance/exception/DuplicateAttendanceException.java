package com.university.attendance.exception;

/** Thrown when a student, course and date combination already has a record. */
public class DuplicateAttendanceException extends Exception {
    public DuplicateAttendanceException(String message) {
        super(message);
    }
}
