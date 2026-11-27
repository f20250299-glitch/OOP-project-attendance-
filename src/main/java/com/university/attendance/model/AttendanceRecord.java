package com.university.attendance.model;

import java.time.Instant;
import java.time.LocalDate;

/** One student's status for one course on one date. */
public class AttendanceRecord {
    private String id;
    private String studentId;
    private String courseId;
    private LocalDate sessionDate;
    private AttendanceStatus status;
    private String markedBy;
    private Instant markedAt;
    private String source;
    private String reason;

    public AttendanceRecord(String id, String studentId, String courseId, LocalDate sessionDate,
                            AttendanceStatus status, String markedBy, Instant markedAt,
                            String source, String reason) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.sessionDate = sessionDate;
        this.status = status;
        this.markedBy = markedBy;
        this.markedAt = markedAt;
        this.source = source;
        this.reason = reason;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public String getMarkedBy() { return markedBy; }
    public void setMarkedBy(String markedBy) { this.markedBy = markedBy; }
    public Instant getMarkedAt() { return markedAt; }
    public void setMarkedAt(Instant markedAt) { this.markedAt = markedAt; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
