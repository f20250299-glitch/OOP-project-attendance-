package com.university.attendance.exception;

/** Thrown when a live session token has expired or no longer rotates. */
public class SessionExpiredException extends Exception {
    public SessionExpiredException(String message) {
        super(message);
    }
}
