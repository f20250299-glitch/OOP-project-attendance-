package com.university.attendance.util;

import org.mindrot.jbcrypt.BCrypt;

import java.util.UUID;

/** Password hashing helper backed by jBCrypt. */
public final class PasswordUtil {
    private static final int COST = 10;

    private PasswordUtil() {
    }

    public static String temporaryPassword() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    /** Hashes a raw password with a randomly generated salt. */
    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(COST));
    }

    /** Verifies a raw password against a stored BCrypt hash. */
    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
