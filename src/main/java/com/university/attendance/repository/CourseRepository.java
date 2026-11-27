package com.university.attendance.repository;

import com.university.attendance.model.Course;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** CSV repository for courses. */
@Component
public class CourseRepository extends CsvRepository<Course> {
    public CourseRepository(DataStore store) {
        super(store, CsvFile.COURSES);
    }

    /** Finds a course by its short code. */
    public Optional<Course> findByCode(String code) {
        return rows().stream()
                .filter(row -> code.equalsIgnoreCase(row.get("code")))
                .map(this::fromRow)
                .findFirst();
    }

    /** Returns active courses assigned to a teacher. */
    public java.util.List<Course> findByTeacher(String teacherId) {
        return findAll().stream()
                .filter(course -> course.isActive())
                .filter(course -> teacherId.equals(course.getTeacherId()))
                .toList();
    }

    @Override
    protected String idOf(Course entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(Course entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("code", entity.getCode());
        row.put("name", entity.getName());
        row.put("credits", String.valueOf(entity.getCredits()));
        row.put("teacherId", entity.getTeacherId() == null ? "" : entity.getTeacherId());
        row.put("active", String.valueOf(entity.isActive()));
        return row;
    }

    @Override
    protected Course fromRow(Map<String, String> row) {
        int credits = parseInteger(row.get("credits"));
        return new Course(row.get("id"), row.get("code"), row.get("name"), credits,
                row.get("teacherId"), Boolean.parseBoolean(row.get("active")));
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value == null ? "0" : value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
