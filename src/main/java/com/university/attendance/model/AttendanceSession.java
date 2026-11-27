package com.university.attendance.model;

import java.time.Instant;
import java.time.LocalDate;

/** Live attendance session with a rotating six-digit code and token. */
public class AttendanceSession {
    private String id;
    private String courseId;
    private LocalDate sessionDate;
    private Instant startsAt;
    private Instant expiresAt;
    private String currentToken;
    private String previousToken;
    private Instant tokenIssuedAt;
    private String code;
    private String createdBy;
    private boolean active;

    public AttendanceSession(String id, String courseId, LocalDate sessionDate, Instant startsAt,
                             Instant expiresAt, String currentToken, String previousToken,
                             Instant tokenIssuedAt, String code, String createdBy, boolean active) {
        this.id = id;
        this.courseId = courseId;
        this.sessionDate = sessionDate;
        this.startsAt = startsAt;
        this.expiresAt = expiresAt;
        this.currentToken = currentToken;
        this.previousToken = previousToken;
        this.tokenIssuedAt = tokenIssuedAt;
        this.code = code;
        this.createdBy = createdBy;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }
    public Instant getStartsAt() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public String getCurrentToken() { return currentToken; }
    public void setCurrentToken(String currentToken) { this.currentToken = currentToken; }
    public String getPreviousToken() { return previousToken; }
    public void setPreviousToken(String previousToken) { this.previousToken = previousToken; }
    public Instant getTokenIssuedAt() { return tokenIssuedAt; }
    public void setTokenIssuedAt(Instant tokenIssuedAt) { this.tokenIssuedAt = tokenIssuedAt; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Returns true when the session has passed its configured end time. */
    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }
}
