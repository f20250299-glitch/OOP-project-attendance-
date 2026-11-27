package com.university.attendance.service;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.model.Role;

import java.time.LocalDate;
import java.time.ZoneId;

/** Central rule for the admin-editable attendance lock window. */
public final class LockRule {
    private LockRule() {
    }

    /** Tests whether a date lies outside the editable window. */
    public static boolean isLocked(LocalDate date, int lockDays, ZoneId zone) {
        return isLocked(date, lockDays, LocalDate.now(zone));
    }

    /** Deterministic overload used by tests. */
    public static boolean isLocked(LocalDate date, int lockDays, LocalDate today) {
        return date.isBefore(today.minusDays(lockDays));
    }

    /** Allows admins always; blocks teachers for locked dates. */
    public static void assertEditable(LocalDate date, int lockDays, LocalDate today, Role role)
            throws AttendanceLockedException {
        if (role == Role.ADMIN) {
            return;
        }
        if (isLocked(date, lockDays, today)) {
            throw new AttendanceLockedException(
                    "Records before " + today.minusDays(lockDays) + " are locked. Ask an administrator.");
        }
    }
}
