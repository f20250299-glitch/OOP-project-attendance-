package com.university.attendance.model;

/** Administrator account with access to settings, users and exports. */
public class Admin extends User {
    public Admin(String id, String username, String passwordHash, String fullName,
                 String email, boolean active, boolean mustChangePassword) {
        super(id, username, passwordHash, fullName, email, active, mustChangePassword);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}
