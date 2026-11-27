package com.university.attendance.service;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.model.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the 14-day lock boundary and admin override. */
class LockRuleTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 26);

    @Test
    void recordsOlderThanWindowAreLocked() {
        assertTrue(LockRule.isLocked(TODAY.minusDays(15), 14, TODAY));
        assertFalse(LockRule.isLocked(TODAY.minusDays(14), 14, TODAY));
    }

    @Test
    void teacherCannotEditLockedRecord() {
        assertThrows(AttendanceLockedException.class,
                () -> LockRule.assertEditable(TODAY.minusDays(15), 14, TODAY, Role.TEACHER));
    }

    @Test
    void adminCanEditLockedRecord() throws AttendanceLockedException {
        LockRule.assertEditable(TODAY.minusDays(30), 14, TODAY, Role.ADMIN);
    }
}
