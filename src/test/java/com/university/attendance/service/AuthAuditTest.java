package com.university.attendance.service;

import com.university.attendance.exception.InvalidLoginException;
import com.university.attendance.model.AuditEntry;
import com.university.attendance.model.Role;
import com.university.attendance.model.Student;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthAuditTest {
    @Test
    void loginFailureSuccessAndPasswordChangeAreAudited(@TempDir Path dir) throws Exception {
        DataStore store = new DataStore(dir);
        store.initialize();
        UserRepository users = new UserRepository(store);
        AuditRepository audit = new AuditRepository(store);
        AppEnvironment environment = new AppEnvironment("UTC", "http://localhost");
        AuthService auth = new AuthService(users, audit, environment);
        users.save(new Student("student-1", "student1", PasswordUtil.hash("student123"),
                "Student One", "student1@example.edu", true, false, "S1"));

        assertThrows(InvalidLoginException.class, () -> auth.login("student1", "wrong", Role.STUDENT));
        auth.login("student1", "student123", Role.STUDENT);
        auth.changePassword("student-1", "student123", "newPassword1");

        List<String> actions = audit.findRecentFirst().stream().map(AuditEntry::getAction).toList();
        assertTrue(actions.contains("LOGIN_FAILURE"));
        assertTrue(actions.contains("LOGIN_SUCCESS"));
        assertTrue(actions.contains("PASSWORD_CHANGE"));
    }
}
