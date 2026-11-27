package com.university.attendance.model;

/** Student account that can mark and review its own attendance. */
public class Student extends User {
    private String studentCode;

    public Student(String id, String username, String passwordHash, String fullName,
                   String email, boolean active, boolean mustChangePassword, String studentCode) {
        super(id, username, passwordHash, fullName, email, active, mustChangePassword);
        this.studentCode = studentCode;
    }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}
