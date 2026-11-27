package com.university.attendance.util;

import com.opencsv.CSVWriter;

import java.io.StringWriter;
import java.util.List;

/** Builds CSV download payloads with OpenCSV quoting rules. */
public final class CsvExporter {
    private CsvExporter() {
    }

    /** Converts headers and rows into CSV text. */
    public static String toCsv(List<String> headers, List<List<String>> rows) {
        StringWriter stringWriter = new StringWriter();
        try (CSVWriter writer = new CSVWriter(stringWriter)) {
            writer.writeNext(headers.toArray(String[]::new));
            for (List<String> row : rows) {
                writer.writeNext(row.toArray(String[]::new));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("CSV export failed.", ex);
        }
        return stringWriter.toString();
    }

    /** Returns null-safe, spreadsheet-safe cell text for CSV rows. */
    public static String cell(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        char first = value.charAt(0);
        return first == '=' || first == '+' || first == '-' || first == '@'
                || first == '\t' || first == '\r' ? "'" + value : value;
    }
}
