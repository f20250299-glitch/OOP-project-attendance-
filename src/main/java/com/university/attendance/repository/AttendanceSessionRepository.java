package com.university.attendance.repository;

import com.university.attendance.model.AttendanceSession;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** CSV repository for live and historical attendance sessions. */
@Component
public class AttendanceSessionRepository extends CsvRepository<AttendanceSession> {
    public AttendanceSessionRepository(DataStore store) {
        super(store, CsvFile.SESSIONS);
    }

    /** Returns sessions that are still active. */
    public List<AttendanceSession> findActive() {
        return findAll().stream().filter(AttendanceSession::isActive).toList();
    }

    /** Finds an active session by its six-digit code. */
    public Optional<AttendanceSession> findActiveByCode(String code) {
        return findActive().stream()
                .filter(session -> code.equals(session.getCode()))
                .findFirst();
    }

    /** Finds an active session by current or previous token. */
    public Optional<AttendanceSession> findActiveByToken(String token) {
        return findActive().stream()
                .filter(session -> token.equals(session.getCurrentToken())
                        || token.equals(session.getPreviousToken()))
                .findFirst();
    }

    /** Finds a session for one course and date. */
    public Optional<AttendanceSession> findByCourseAndDate(String courseId, LocalDate date) {
        return findAll().stream()
                .filter(session -> courseId.equals(session.getCourseId()))
                .filter(session -> date.equals(session.getSessionDate()))
                .findFirst();
    }

    @Override
    protected String idOf(AttendanceSession entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(AttendanceSession entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("courseId", entity.getCourseId());
        row.put("sessionDate", entity.getSessionDate().toString());
        row.put("startsAt", String.valueOf(entity.getStartsAt().toEpochMilli()));
        row.put("expiresAt", String.valueOf(entity.getExpiresAt().toEpochMilli()));
        row.put("currentToken", entity.getCurrentToken());
        row.put("previousToken", entity.getPreviousToken() == null ? "" : entity.getPreviousToken());
        row.put("tokenIssuedAt", String.valueOf(entity.getTokenIssuedAt().toEpochMilli()));
        row.put("code", entity.getCode());
        row.put("createdBy", entity.getCreatedBy());
        row.put("active", String.valueOf(entity.isActive()));
        return row;
    }

    @Override
    protected AttendanceSession fromRow(Map<String, String> row) {
        return new AttendanceSession(
                row.get("id"), row.get("courseId"), LocalDate.parse(row.get("sessionDate")),
                epoch(row.get("startsAt")), epoch(row.get("expiresAt")), row.get("currentToken"),
                blankToNull(row.get("previousToken")), epoch(row.get("tokenIssuedAt")),
                row.get("code"), row.get("createdBy"), Boolean.parseBoolean(row.get("active")));
    }

    private Instant epoch(String value) {
        return Instant.ofEpochMilli(Long.parseLong(value == null || value.isBlank() ? "0" : value));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
