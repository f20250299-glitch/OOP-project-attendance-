package com.university.attendance.model;

/** A university course, optionally assigned to a teacher. */
public class Course {
    private String id;
    private String code;
    private String name;
    private int credits;
    private String teacherId;
    private boolean active;

    public Course(String id, String code, String name, int credits, String teacherId, boolean active) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.teacherId = teacherId;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Returns the label shown in selection components. */
    public String displayName() {
        return code + " - " + name;
    }
}
