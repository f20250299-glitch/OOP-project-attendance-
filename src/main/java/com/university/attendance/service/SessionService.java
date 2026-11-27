package com.university.attendance.service;

import com.university.attendance.exception.ValidationException;
import com.university.attendance.model.AttendanceSession;
import com.university.attendance.model.Course;
import com.university.attendance.model.Role;
import com.university.attendance.repository.AttendanceRecordRepository;
import com.university.attendance.repository.AttendanceSessionRepository;
import com.university.attendance.repository.CourseRepository;
import com.university.attendance.repository.EnrollmentRepository;
import com.university.attendance.util.AppEnvironment;
import com.university.attendance.util.AppLogger;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class SessionService {
    private static final int ROTATION_SECONDS = 30;
    private static final int GRACE_SECONDS = 5;

    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository attendance;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AppEnvironment environment;
    private final ScheduledExecutorService scheduler;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Object rotationLock = new Object();

    public SessionService(AttendanceSessionRepository sessions, AttendanceRecordRepository attendance,
                          CourseRepository courses, EnrollmentRepository enrollments, AppEnvironment environment) {
        this.sessions = sessions;
        this.attendance = attendance;
        this.courses = courses;
        this.enrollments = enrollments;
        this.environment = environment;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "qr-token-rotation");
            thread.setDaemon(true);
            return thread;
        });
    }

    @PostConstruct
    public void startScheduler() {
        scheduler.scheduleAtFixedRate(this::rotateAllSafely, 1, 1, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void stopScheduler() {
        scheduler.shutdownNow();
    }

    public AttendanceSession startSession(String teacherId, String courseId, int durationMinutes)
            throws ValidationException {
        if (durationMinutes < 1 || durationMinutes > 120) {
            throw new ValidationException("Session duration must be between 1 and 120 minutes.");
        }
        Course course = courses.findById(courseId).orElseThrow(() -> new ValidationException("Course not found."));
        if (!course.isActive() || !teacherId.equals(course.getTeacherId())) {
            throw new ValidationException("You do not manage this course.");
        }
        stopCourseSessions(courseId);
        Instant now = environment.now();
        LocalDate date = environment.today();
        AttendanceSession session = new AttendanceSession(
                "session-" + UUID.randomUUID(), courseId, date, now,
                now.plusSeconds(durationMinutes * 60L), newToken(), null, now,
                newCode(), teacherId, true);
        sessions.save(session);
        AppLogger.info("Started session " + session.getId() + " for course " + courseId);
        return session;
    }

    public void stopCourseSessions(String courseId) {
        synchronized (rotationLock) {
            sessions.findActive().stream()
                    .filter(session -> courseId.equals(session.getCourseId()))
                    .forEach(session -> deactivate(session));
        }
    }

    public void stop(String sessionId) {
        synchronized (rotationLock) {
            sessions.findById(sessionId).ifPresent(this::deactivate);
        }
    }

    public void stop(String sessionId, String actorId, Role role) throws ValidationException {
        synchronized (rotationLock) {
            AttendanceSession session = sessions.findById(sessionId)
                    .orElseThrow(() -> new ValidationException("Session not found."));
            if (role != Role.ADMIN && !actorId.equals(session.getCreatedBy())) {
                throw new ValidationException("You do not own this session.");
            }
            deactivate(session);
        }
    }

    public Optional<AttendanceSession> findByCodeOrToken(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String input = value.trim();
        Optional<AttendanceSession> byCode = sessions.findActiveByCode(input)
                .filter(session -> !session.isExpired(environment.now()));
        if (byCode.isPresent()) {
            return byCode;
        }
        return sessions.findActiveByToken(input)
                .filter(session -> !session.isExpired(environment.now()))
                .filter(session -> isTokenAcceptable(session, input, environment.now()));
    }

    public Optional<AttendanceSession> findByIdAndCodeOrToken(String sessionId, String value) {
        if (sessionId == null || sessionId.isBlank() || value == null || value.isBlank()) {
            return Optional.empty();
        }
        String input = value.trim();
        return sessions.findById(sessionId)
                .filter(AttendanceSession::isActive)
                .filter(session -> !session.isExpired(environment.now()))
                .filter(session -> input.equals(session.getCode()) || isTokenAcceptable(session, input, environment.now()));
    }

    public boolean isTokenAcceptable(AttendanceSession session, String token, Instant now) {
        if (token == null || token.isBlank()) {
            return false;
        }
        if (token.equals(session.getCurrentToken())) {
            return true;
        }
        return token.equals(session.getPreviousToken())
                && session.getTokenIssuedAt() != null
                && !now.isAfter(session.getTokenIssuedAt().plusSeconds(GRACE_SECONDS));
    }

    /** Rechecks live session state before an attendance write. */
    public boolean isStillValid(AttendanceSession session, String credential, Instant now) {
        if (session == null) {
            return false;
        }
        AttendanceSession latest = sessions.findById(session.getId()).orElse(null);
        if (latest == null || !latest.isActive() || latest.isExpired(now)) {
            return false;
        }
        if (credential == null || credential.isBlank()) {
            return true;
        }
        String input = credential.trim();
        return input.equals(latest.getCode()) || isTokenAcceptable(latest, input, now);
    }

    public String qrUrl(AttendanceSession session) {
        return environment.baseUrl() + "/mark?session=" + session.getId()
                + "&token=" + session.getCurrentToken();
    }

    public long secondsToRotation(AttendanceSession session) {
        if (session.getTokenIssuedAt() == null) {
            return ROTATION_SECONDS;
        }
        long elapsed = environment.now().getEpochSecond() - session.getTokenIssuedAt().getEpochSecond();
        return Math.max(0, ROTATION_SECONDS - elapsed);
    }

    public int markedCount(AttendanceSession session) {
        return (int) attendance.findByCourseAndDate(session.getCourseId(), session.getSessionDate()).stream()
                .filter(record -> "QR".equals(record.getSource()))
                .filter(record -> !record.getMarkedAt().isBefore(session.getStartsAt()))
                .filter(record -> !record.getMarkedAt().isAfter(session.getExpiresAt()))
                .count();
    }

    public int enrolledCount(String courseId) {
        return enrollments.studentIdsFor(courseId).size();
    }

    private void rotateAllSafely() {
        try {
            synchronized (rotationLock) {
                Instant now = environment.now();
                for (AttendanceSession session : sessions.findActive()) {
                    if (session.getTokenIssuedAt() == null
                            || now.getEpochSecond() - session.getTokenIssuedAt().getEpochSecond() >= ROTATION_SECONDS) {
                        rotate(session, now);
                    }
                }
            }
        } catch (RuntimeException ex) {
            AppLogger.warn("QR token rotation failed: " + ex.getMessage());
        }
    }

    private void rotate(AttendanceSession session, Instant now) {
        if (session.isExpired(now)) {
            deactivate(session);
            return;
        }
        session.setPreviousToken(session.getCurrentToken());
        session.setCurrentToken(newToken());
        session.setCode(newCode());
        session.setTokenIssuedAt(now);
        sessions.save(session);
    }

    private void deactivate(AttendanceSession session) {
        session.setActive(false);
        sessions.save(session);
    }

    private String newToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String newCode() {
        for (int attempt = 0; attempt < 100; attempt++) {
            String candidate = String.format(Locale.ROOT, "%06d", secureRandom.nextInt(1_000_000));
            if (sessions.findActiveByCode(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique attendance code.");
    }
}
