package com.university.attendance.service;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.model.User;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.SettingsRepository;
import com.university.attendance.repository.UserRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminServiceTest {
    @Test
    void createUserReturnsTemporaryPasswordThatMatchesStoredHash(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);

        String temporaryPassword = fixture.admin.createUser("admin-1", Role.STUDENT,
                "student2", "Student Two", "student2@example.edu", "S2");
        User created = fixture.users.findByUsername("student2").orElseThrow();

        assertTrue(created.isMustChangePassword());
        assertTrue(PasswordUtil.matches(temporaryPassword, created.getPasswordHash()));
    }

    @Test
    void resetPasswordReturnsTemporaryPasswordThatMatchesStoredHash(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        fixture.admin.createUser("admin-1", Role.STUDENT,
                "student2", "Student Two", "student2@example.edu", "S2");
        User created = fixture.users.findByUsername("student2").orElseThrow();

        String temporaryPassword = fixture.admin.resetPassword("admin-1", created.getId());
        User reset = fixture.users.findById(created.getId()).orElseThrow();

        assertTrue(reset.isMustChangePassword());
        assertTrue(PasswordUtil.matches(temporaryPassword, reset.getPasswordHash()));
    }

    @Test
    void updateCourseRejectsAnExistingCourseCode(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        fixture.admin.createCourse("admin-1", "CS101", "Intro", 3, "");
        Course second = fixture.admin.createCourse("admin-1", "CS102", "Data", 3, "");

        assertThrows(ValidationException.class, () -> fixture.admin.updateCourse(
                "admin-1", second.getId(), "CS101", "Duplicate", 3, ""));
    }

    @Test
    void enrollRejectsArchivedCourses(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        fixture.admin.createUser("admin-1", Role.STUDENT,
                "student2", "Student Two", "student2@example.edu", "S2");
        User student = fixture.users.findByUsername("student2").orElseThrow();
        Course course = fixture.admin.createCourse("admin-1", "CS101", "Intro", 3, "");
        fixture.admin.setCourseActive("admin-1", course.getId(), false);

        assertThrows(ValidationException.class,
                () -> fixture.admin.enroll("admin-1", student.getId(), course.getId()));
    }

    private static final class Fixture {
        private final DataStore store;
        private final UserRepository users;
        private final CourseRepository courses;
        private final EnrollmentRepository enrollments;
        private final AdminService admin;

        private Fixture(Path dir) {
            store = new DataStore(dir);
            store.initialize();
            users = new UserRepository(store);
            courses = new CourseRepository(store);
            enrollments = new EnrollmentRepository(store);
            SettingsService settings = new SettingsService(new SettingsRepository(store));
            admin = new AdminService(users, courses, enrollments, new AuditRepository(store),
                    settings, new AppEnvironment("UTC", "http://localhost"));
        }
    }
}
