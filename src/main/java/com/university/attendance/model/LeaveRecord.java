package com.university.attendance.model;

import java.time.LocalDate;

/** Approved leave over a date range, including a mandatory reason. */
public class LeaveRecord {
    private String id;
    private String studentId;
    private String courseId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveType leaveType;
    private String reason;
    private String createdBy;
    private String attendanceRecordIds = "";

    public LeaveRecord(String id, String studentId, String courseId, LocalDate startDate,
                       LocalDate endDate, LeaveType leaveType, String reason, String createdBy) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaveType = leaveType;
        this.reason = reason;
        this.createdBy = createdBy;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LeaveType getLeaveType() { return leaveType; }
    public void setLeaveType(LeaveType leaveType) { this.leaveType = leaveType; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getAttendanceRecordIds() { return attendanceRecordIds; }
    public void setAttendanceRecordIds(String attendanceRecordIds) {
        this.attendanceRecordIds = attendanceRecordIds == null ? "" : attendanceRecordIds;
    }

    /** Returns true when the given date falls inside this leave. */
    public boolean covers(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}
