package com.university.attendance.service;

/** Exposes stable column headers for generated reports. */
public interface Reportable {
    java.util.List<String> columnHeaders();
}
