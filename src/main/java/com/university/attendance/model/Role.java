package com.university.attendance.model;

/** Supported application roles and their landing routes. */
public enum Role {
    ADMIN("/admin/dashboard"),
    TEACHER("/teacher/dashboard"),
    STUDENT("/student/dashboard");

    private final String homeRoute;

    Role(String homeRoute) {
        this.homeRoute = homeRoute;
    }

    /** Returns the default route for this role. */
    public String getHomeRoute() {
        return homeRoute;
    }
}
