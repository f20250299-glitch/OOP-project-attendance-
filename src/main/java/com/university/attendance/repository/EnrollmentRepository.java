package com.university.attendance.repository;

import com.university.attendance.model.Enrollment;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** CSV repository for student-to-course enrollments. */
@Component
public class EnrollmentRepository extends CsvRepository<Enrollment> {
    public EnrollmentRepository(DataStore store) {
        super(store, CsvFile.ENROLLMENTS);
    }

    /** Returns all course ids for a student. */
    public List<String> courseIdsFor(String studentId) {
        return rows().stream()
                .filter(row -> studentId.equals(row.get("studentId")))
                .map(row -> row.get("courseId"))
                .toList();
    }

    /** Returns all student ids for a course. */
    public List<String> studentIdsFor(String courseId) {
        return rows().stream()
                .filter(row -> courseId.equals(row.get("courseId")))
                .map(row -> row.get("studentId"))
                .toList();
    }

    /** Checks enrollment without loading domain objects. */
    public boolean isEnrolled(String studentId, String courseId) {
        return rows().stream().anyMatch(row -> studentId.equals(row.get("studentId"))
                && courseId.equals(row.get("courseId")));
    }

    public java.util.Optional<Enrollment> findPair(String studentId, String courseId) {
        return findById(key(studentId, courseId));
    }

    public void deletePair(String studentId, String courseId) {
        deleteById(key(studentId, courseId));
    }

    public void deleteStudent(String studentId) {
        updateRows(current -> {
            current.removeIf(row -> studentId.equals(row.get("studentId")));
            return current;
        });
    }

    public static String key(String studentId, String courseId) {
        return studentId + "|" + courseId;
    }

    @Override
    protected String rowId(Map<String, String> row) {
        return key(row.get("studentId"), row.get("courseId"));
    }

    @Override
    protected String idOf(Enrollment entity) {
        return entity.getStudentId() + "|" + entity.getCourseId();
    }

    @Override
    protected Map<String, String> toRow(Enrollment entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("studentId", entity.getStudentId());
        row.put("courseId", entity.getCourseId());
        return row;
    }

    @Override
    protected Enrollment fromRow(Map<String, String> row) {
        return new Enrollment(row.get("studentId"), row.get("courseId"));
    }
}
