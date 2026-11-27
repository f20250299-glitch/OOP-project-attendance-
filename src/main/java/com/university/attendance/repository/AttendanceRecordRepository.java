package com.university.attendance.repository;

import com.university.attendance.model.AttendanceRecord;
import com.university.attendance.model.AttendanceStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** CSV repository for attendance records with an enforced natural key. */
@Component
public class AttendanceRecordRepository extends CsvRepository<AttendanceRecord> {
    public AttendanceRecordRepository(DataStore store) {
        super(store, CsvFile.ATTENDANCE);
    }

    /** Returns the record for the unique student/course/date key. */
    public Optional<AttendanceRecord> findByUnique(String studentId, String courseId, LocalDate date) {
        return findAll().stream()
                .filter(record -> studentId.equals(record.getStudentId()))
                .filter(record -> courseId.equals(record.getCourseId()))
                .filter(record -> date.equals(record.getSessionDate()))
                .findFirst();
    }

    public boolean saveIfAbsent(AttendanceRecord record) {
        boolean[] saved = {false};
        updateRows(current -> {
            boolean exists = current.stream().anyMatch(row -> record.getStudentId().equals(row.get("studentId"))
                    && record.getCourseId().equals(row.get("courseId"))
                    && record.getSessionDate().toString().equals(row.get("sessionDate")));
            if (exists) {
                return current;
            }
            current.add(toStorableRow(record));
            saved[0] = true;
            return current;
        });
        return saved[0];
    }

    /** Writes all records in one locked update and returns the rows they replaced. */
    public List<AttendanceRecord> upsertAll(List<AttendanceRecord> entities) {
        List<AttendanceRecord> previous = new ArrayList<>();
        updateRows(current -> {
            for (AttendanceRecord entity : entities) {
                int index = indexOfNaturalKey(current, entity.getStudentId(),
                        entity.getCourseId(), entity.getSessionDate());
                if (index >= 0) {
                    previous.add(fromRow(current.get(index)));
                    Map<String, String> stored = toStorableRow(entity);
                    stored.put("id", current.get(index).get("id"));
                    current.set(index, stored);
                } else {
                    previous.add(null);
                    current.add(toStorableRow(entity));
                }
            }
            return current;
        });
        return previous;
    }

    public void deleteByNaturalKey(String studentId, String courseId, LocalDate date) {
        updateRows(current -> {
            current.removeIf(row -> studentId.equals(row.get("studentId"))
                    && courseId.equals(row.get("courseId"))
                    && date.toString().equals(row.get("sessionDate")));
            return current;
        });
    }

    /** Returns records for the supplied ids. */
    public List<AttendanceRecord> findByIds(List<String> ids) {
        return findAll().stream()
                .filter(record -> ids.contains(record.getId()))
                .toList();
    }

    /** Deletes records by id in one locked update. */
    public void deleteByIds(List<String> ids) {
        updateRows(current -> {
            current.removeIf(row -> ids.contains(row.get("id")));
            return current;
        });
    }

    /** Returns all records for a student, newest first. */
    public List<AttendanceRecord> findByStudent(String studentId) {
        return findAll().stream()
                .filter(record -> studentId.equals(record.getStudentId()))
                .sorted(Comparator.comparing(AttendanceRecord::getSessionDate).reversed())
                .toList();
    }

    /** Returns all records for a course and student. */
    public List<AttendanceRecord> findByStudentAndCourse(String studentId, String courseId) {
        return findByStudent(studentId).stream()
                .filter(record -> courseId.equals(record.getCourseId()))
                .toList();
    }

    /** Returns all records for one course on one date. */
    public List<AttendanceRecord> findByCourseAndDate(String courseId, LocalDate date) {
        return findAll().stream()
                .filter(record -> courseId.equals(record.getCourseId()))
                .filter(record -> date.equals(record.getSessionDate()))
                .toList();
    }

    /** Returns all attendance records inside an inclusive date range. */
    public List<AttendanceRecord> findByRange(LocalDate from, LocalDate to) {
        return findAll().stream()
                .filter(record -> !record.getSessionDate().isBefore(from))
                .filter(record -> !record.getSessionDate().isAfter(to))
                .toList();
    }

    private static int indexOfNaturalKey(List<Map<String, String>> current, String studentId,
                                         String courseId, LocalDate date) {
        for (int i = 0; i < current.size(); i++) {
            Map<String, String> row = current.get(i);
            if (studentId.equals(row.get("studentId"))
                    && courseId.equals(row.get("courseId"))
                    && date.toString().equals(row.get("sessionDate"))) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected String idOf(AttendanceRecord entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(AttendanceRecord entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("studentId", entity.getStudentId());
        row.put("courseId", entity.getCourseId());
        row.put("sessionDate", entity.getSessionDate().toString());
        row.put("status", entity.getStatus().name());
        row.put("markedBy", entity.getMarkedBy() == null ? "" : entity.getMarkedBy());
        row.put("markedAt", String.valueOf(entity.getMarkedAt().toEpochMilli()));
        row.put("source", entity.getSource());
        row.put("reason", entity.getReason() == null ? "" : entity.getReason());
        return row;
    }

    @Override
    protected AttendanceRecord fromRow(Map<String, String> row) {
        return new AttendanceRecord(
                row.get("id"), row.get("studentId"), row.get("courseId"),
                LocalDate.parse(row.get("sessionDate")),
                AttendanceStatus.valueOf(row.get("status")), row.get("markedBy"),
                Instant.ofEpochMilli(Long.parseLong(row.get("markedAt"))),
                row.get("source"), row.get("reason"));
    }
}
