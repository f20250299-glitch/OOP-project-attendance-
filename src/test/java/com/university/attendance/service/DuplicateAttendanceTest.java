package com.university.attendance.service;

import com.university.attendance.exception.DuplicateAttendanceException;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.Course;
import com.university.attendance.model.Enrollment;
import com.university.attendance.model.Role;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.AuditRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.repository.LeaveRepository;
import com.university.attendance.repository.SettingsRepository;
import com.university.attendance.util.AppEnvironment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies the unique student/course/date rule in the shared service. */
class DuplicateAttendanceTest {
    @Test
    void secondMarkForSameDayIsRejected(@TempDir Path dir) throws Exception {
        DataStore store = new DataStore(dir);
        store.initialize();
        SettingsRepository settingsRepo = new SettingsRepository(store);
        settingsRepo.setValue(SettingsService.THRESHOLD, "75");
        settingsRepo.setValue(SettingsService.LOCK_DAYS, "14");
        SettingsService settings = new SettingsService(settingsRepo);

        AppEnvironment environment = new AppEnvironment("UTC", "http://localhost");
        AttendanceRecordRepository records = new AttendanceRecordRepository(store);
        AttendanceSessionRepository sessions = new AttendanceSessionRepository(store);
        CourseRepository courses = new CourseRepository(store);
        courses.save(new Course("course-1", "CS101", "Intro to Computing", 3, "teacher-1", true));
        EnrollmentRepository enrollments = new EnrollmentRepository(store);
        enrollments.save(new Enrollment("student-1", "course-1"));

        Instant now = environment.now();
        AttendanceSession session = new AttendanceSession("session-1", "course-1",
                environment.today(), now, now.plusSeconds(600), "token", null, now,
                "123456", "teacher-1", true);
        sessions.save(session);

        SessionService sessionService = new SessionService(sessions, records, courses, enrollments, environment);
        AttendanceService service = new AttendanceService(records, sessions, courses, enrollments,
                new AuditRepository(store), new LeaveRepository(store), sessionService,
                settings, environment);

        service.markInSession("student-1", session, Role.STUDENT);
        assertThrows(DuplicateAttendanceException.class,
                () -> service.markInSession("student-1", session, Role.STUDENT));
    }
}
