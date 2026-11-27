package com.university.attendance.util;

import com.university.attendance.exception.ValidationException;

/** Common input checks used by services and forms. */
public final class Validator {
    private Validator() {
    }

    /** Requires a non-blank value and returns its trimmed form. */
    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    /** Requires a simple alphanumeric username. */
    public static String username(String value) throws ValidationException {
        String text = requireText(value, "Username");
        if (!text.matches("[A-Za-z0-9_.-]{3,40}")) {
            throw new ValidationException("Use 3-40 letters, numbers, dots, dashes or underscores.");
        }
        return text;
    }

    /** Requires a password of at least eight characters. */
    public static String password(String value) throws ValidationException {
        String text = requireText(value, "Password");
        if (text.length() < 8) {
            throw new ValidationException("Password must contain at least 8 characters.");
        }
        return text;
    }

    /** Validates an optional email address. */
    public static String email(String value) throws ValidationException {
        if (value == null || value.isBlank()) {
            return "";
        }
        String text = value.trim();
        if (!text.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException("Enter a valid email address.");
        }
        return text;
    }
}
