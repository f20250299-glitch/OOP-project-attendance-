package com.university.attendance.service;

/** Marks a service that can produce a CSV payload. */
public interface Exportable {
    String toCsv();
}
