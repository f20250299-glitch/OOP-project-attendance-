package com.university.attendance.exception;

/** Thrown when credentials or the selected role do not match an active account. */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
