package com.university.attendance.util;

import com.university.attendance.model.Admin;
import com.university.attendance.model.Role;
import com.university.attendance.model.Student;
import com.university.attendance.model.Teacher;
import com.university.attendance.model.User;

import java.util.Map;

/** Factory that rebuilds polymorphic User subclasses from CSV rows. */
public final class UserFactory {
    private UserFactory() {
    }

    /** Creates a concrete User from a users.csv row. */
    public static User fromRow(Map<String, String> row) {
        Role role = Role.valueOf(row.get("role"));
        String id = row.get("id");
        String username = row.get("username");
        String hash = row.get("passwordHash");
        String fullName = row.get("fullName");
        String email = row.get("email");
        boolean active = Boolean.parseBoolean(row.get("active"));
        boolean change = Boolean.parseBoolean(row.get("mustChangePassword"));
        return switch (role) {
            case ADMIN -> new Admin(id, username, hash, fullName, email, active, change);
            case TEACHER -> new Teacher(id, username, hash, fullName, email, active, change,
                    row.getOrDefault("department", ""));
            case STUDENT -> new Student(id, username, hash, fullName, email, active, change,
                    row.getOrDefault("studentCode", ""));
        };
    }

    /** Creates a concrete User from explicit values. */
    public static User create(Role role, String id, String username, String hash, String fullName,
                              String email, boolean active, boolean change, String extra) {
        return switch (role) {
            case ADMIN -> new Admin(id, username, hash, fullName, email, active, change);
            case TEACHER -> new Teacher(id, username, hash, fullName, email, active, change, extra);
            case STUDENT -> new Student(id, username, hash, fullName, email, active, change, extra);
        };
    }
}
