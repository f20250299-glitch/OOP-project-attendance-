package com.university.attendance.service;

import com.university.attendance.model.Course;
import com.university.attendance.model.Enrollment;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.DataStore;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.util.AppEnvironment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionServiceTest {
    @Test
    void previousTokenIsAcceptedOnlyInsideTheGraceWindow(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        var session = fixture.service.startSession("teacher-1", "course-1", 10);
        Instant issued = fixture.environment.now();
        session.setCurrentToken("current-token");
        session.setPreviousToken("previous-token");
        session.setTokenIssuedAt(issued);
        fixture.sessions.save(session);

        assertTrue(fixture.service.findByCodeOrToken("previous-token").isPresent());
        assertTrue(fixture.service.isStillValid(session, "current-token", issued));

        session.setTokenIssuedAt(issued.minusSeconds(6));
        fixture.sessions.save(session);

        assertTrue(fixture.service.findByCodeOrToken("previous-token").isEmpty());
        assertFalse(fixture.service.isStillValid(session, "previous-token", issued));
    }

    @Test
    void stoppedSessionIsRejectedBeforeWritingAttendance(@TempDir Path dir) throws Exception {
        Fixture fixture = new Fixture(dir);
        var session = fixture.service.startSession("teacher-1", "course-1", 10);

        fixture.service.stop(session.getId());

        assertFalse(fixture.service.isStillValid(session, session.getCurrentToken(), fixture.environment.now()));
    }

    private static final class Fixture {
        private final AppEnvironment environment;
        private final AttendanceSessionRepository sessions;
        private final SessionService service;

        private Fixture(Path dir) {
            DataStore store = new DataStore(dir);
            store.initialize();
            environment = new AppEnvironment("UTC", "http://localhost");
            AttendanceRecordRepository records = new AttendanceRecordRepository(store);
            sessions = new AttendanceSessionRepository(store);
            CourseRepository courses = new CourseRepository(store);
            courses.save(new Course("course-1", "CS101", "Intro", 3, "teacher-1", true));
            EnrollmentRepository enrollments = new EnrollmentRepository(store);
            enrollments.save(new Enrollment("student-1", "course-1"));
            service = new SessionService(sessions, records, courses, enrollments, environment);
        }
    }
}
