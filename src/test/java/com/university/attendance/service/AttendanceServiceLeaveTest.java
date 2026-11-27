package com.university.attendance.service;

import com.university.attendance.exception.AttendanceLockedException;
import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import com.university.attendance.model.Course;
import com.university.attendance.model.Enrollment;
import com.university.attendance.model.LeaveRecord;
import com.university.attendance.model.LeaveType;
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
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceServiceLeaveTest {
    @Test
    void leaveCreatesExcusedRecordThatCancellationRemoves(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        LocalDate date = fixture.environment.today();

        fixture.service.applyLeave("teacher-1", "student-1", "course-1", date, date,
                LeaveType.EXCUSED, "Family event", Role.TEACHER);
        AttendanceRecord created = fixture.records.findByUnique("student-1", "course-1", date).orElseThrow();
        assertEquals(AttendanceStatus.EXCUSED, created.getStatus());
        assertEquals("LEAVE", created.getSource());

        LeaveRecord leave = fixture.leaves.findAll().get(0);
        assertFalse(leave.getAttendanceRecordIds().isBlank());
        fixture.service.cancelLeave("teacher-1", leave.getId(), Role.TEACHER);

        assertTrue(fixture.records.findByUnique("student-1", "course-1", date).isEmpty());
        assertTrue(fixture.leaves.findAll().isEmpty());
    }

    @Test
    void leaveDoesNotOverwriteAnExistingMark(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        LocalDate date = fixture.environment.today();
        fixture.records.save(new AttendanceRecord("record-1", "student-1", "course-1", date,
                AttendanceStatus.PRESENT, "teacher-1", Instant.now(), "MANUAL", ""));

        fixture.service.applyLeave("teacher-1", "student-1", "course-1", date, date,
                LeaveType.MEDICAL, "Doctor note", Role.TEACHER);

        LeaveRecord leave = fixture.leaves.findAll().get(0);
        assertEquals("", leave.getAttendanceRecordIds());
        fixture.service.cancelLeave("teacher-1", leave.getId(), Role.TEACHER);

        AttendanceRecord preserved = fixture.records.findByUnique("student-1", "course-1", date).orElseThrow();
        assertEquals(AttendanceStatus.PRESENT, preserved.getStatus());
        assertEquals("MANUAL", preserved.getSource());
    }

    @Test
    void leaveCannotBypassTheLockWindow(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        LocalDate lockedDate = fixture.environment.today().minusDays(15);

        assertThrows(AttendanceLockedException.class, () -> fixture.service.applyLeave(
                "teacher-1", "student-1", "course-1", lockedDate, lockedDate,
                LeaveType.EXCUSED, "Old absence", Role.TEACHER));
    }

    private static final class Fixture {
        private final AppEnvironment environment;
        private final AttendanceRecordRepository records;
        private final LeaveRepository leaves;
        private final AttendanceService service;

        private Fixture(Path dir) {
            DataStore store = new DataStore(dir);
            store.initialize();
            SettingsRepository settingsRepository = new SettingsRepository(store);
            settingsRepository.setValue(SettingsService.LOCK_DAYS, "14");
            settingsRepository.setValue(SettingsService.THRESHOLD, "75");
            SettingsService settings = new SettingsService(settingsRepository);
            environment = new AppEnvironment("UTC", "http://localhost");
            records = new AttendanceRecordRepository(store);
            AttendanceSessionRepository sessions = new AttendanceSessionRepository(store);
            CourseRepository courses = new CourseRepository(store);
            courses.save(new Course("course-1", "CS101", "Intro", 3, "teacher-1", true));
            EnrollmentRepository enrollments = new EnrollmentRepository(store);
            enrollments.save(new Enrollment("student-1", "course-1"));
            leaves = new LeaveRepository(store);
            SessionService sessionService = new SessionService(sessions, records, courses, enrollments, environment);
            service = new AttendanceService(records, sessions, courses, enrollments,
                    new AuditRepository(store), leaves, sessionService, settings, environment);
        }
    }
}
