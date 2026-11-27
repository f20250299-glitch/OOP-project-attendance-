package com.university.attendance.model;

/** Abstract base for all authenticated people. Demonstrates abstraction. */
public abstract class User {
    private String id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private boolean active;
    private boolean mustChangePassword;

    protected User(String id, String username, String passwordHash, String fullName,
                   String email, boolean active, boolean mustChangePassword) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.active = active;
        this.mustChangePassword = mustChangePassword;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }

    /** Returns the role implemented by the concrete subclass. */
    public abstract Role getRole();

    /** Returns the landing route for the concrete subclass. */
    public String getHomeRoute() {
        return getRole().getHomeRoute();
    }

    /** Returns two initials used by avatar components. */
    public String getInitials() {
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isBlank()) {
            return "?";
        }
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
