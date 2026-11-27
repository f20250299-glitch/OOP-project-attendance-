package com.university.attendance.repository;

import com.university.attendance.model.LeaveRecord;
import com.university.attendance.model.LeaveType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** CSV repository for authorised leave records. */
@Component
public class LeaveRepository extends CsvRepository<LeaveRecord> {
    public LeaveRepository(DataStore store) {
        super(store, CsvFile.LEAVES);
    }

    /** Returns leave records for a student. */
    public List<LeaveRecord> findByStudent(String studentId) {
        return findAll().stream().filter(leave -> studentId.equals(leave.getStudentId())).toList();
    }

    /** Returns leave records covering a course and date. */
    public List<LeaveRecord> findByCourseAndDate(String courseId, LocalDate date) {
        return findAll().stream()
                .filter(leave -> courseId.equals(leave.getCourseId()))
                .filter(leave -> leave.covers(date))
                .toList();
    }

    @Override
    protected String idOf(LeaveRecord entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(LeaveRecord entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("studentId", entity.getStudentId());
        row.put("courseId", entity.getCourseId());
        row.put("startDate", entity.getStartDate().toString());
        row.put("endDate", entity.getEndDate().toString());
        row.put("leaveType", entity.getLeaveType().name());
        row.put("reason", entity.getReason());
        row.put("createdBy", entity.getCreatedBy());
        row.put("attendanceRecordIds", entity.getAttendanceRecordIds());
        return row;
    }

    @Override
    protected LeaveRecord fromRow(Map<String, String> row) {
        LeaveRecord leave = new LeaveRecord(row.get("id"), row.get("studentId"), row.get("courseId"),
                LocalDate.parse(row.get("startDate")), LocalDate.parse(row.get("endDate")),
                LeaveType.valueOf(row.get("leaveType")), row.get("reason"), row.get("createdBy"));
        leave.setAttendanceRecordIds(row.get("attendanceRecordIds"));
        return leave;
    }
}
