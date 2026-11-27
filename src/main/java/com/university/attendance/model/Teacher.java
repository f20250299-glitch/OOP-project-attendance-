package com.university.attendance.model;

/** Teacher account that can take attendance for assigned courses. */
public class Teacher extends User {
    private String department;

    public Teacher(String id, String username, String passwordHash, String fullName,
                   String email, boolean active, boolean mustChangePassword, String department) {
        super(id, username, passwordHash, fullName, email, active, mustChangePassword);
        this.department = department;
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public Role getRole() {
        return Role.TEACHER;
    }
}
