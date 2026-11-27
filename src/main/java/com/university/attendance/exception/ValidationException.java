package com.university.attendance.exception;

/** Thrown when user input fails validation rules. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
