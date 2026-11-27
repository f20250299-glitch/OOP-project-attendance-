package com.university.attendance.repository;

import com.university.attendance.model.Student;
import com.university.attendance.model.Teacher;
import com.university.attendance.model.User;
import com.university.attendance.util.UserFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** CSV repository for polymorphic users. */
@Component
public class UserRepository extends CsvRepository<User> {
    public UserRepository(DataStore store) {
        super(store, CsvFile.USERS);
    }

    /** Finds an account by its unique login name. */
    public Optional<User> findByUsername(String username) {
        return rows().stream()
                .filter(row -> username.equalsIgnoreCase(row.get("username")))
                .map(this::fromRow)
                .findFirst();
    }

    /** Finds a student by id with a typed return value. */
    public Optional<Student> findStudentById(String id) {
        return findById(id).filter(Student.class::isInstance).map(Student.class::cast);
    }

    /** Finds a teacher by id with a typed return value. */
    public Optional<Teacher> findTeacherById(String id) {
        return findById(id).filter(Teacher.class::isInstance).map(Teacher.class::cast);
    }

    @Override
    protected String idOf(User entity) {
        return entity.getId();
    }

    @Override
    protected Map<String, String> toRow(User entity) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", entity.getId());
        row.put("username", entity.getUsername());
        row.put("passwordHash", entity.getPasswordHash());
        row.put("fullName", entity.getFullName());
        row.put("email", entity.getEmail());
        row.put("role", entity.getRole().name());
        row.put("active", String.valueOf(entity.isActive()));
        row.put("mustChangePassword", String.valueOf(entity.isMustChangePassword()));
        row.put("department", entity instanceof Teacher teacher ? teacher.getDepartment() : "");
        row.put("studentCode", entity instanceof Student student ? student.getStudentCode() : "");
        return row;
    }

    @Override
    protected User fromRow(Map<String, String> row) {
        return UserFactory.fromRow(row);
    }
}
