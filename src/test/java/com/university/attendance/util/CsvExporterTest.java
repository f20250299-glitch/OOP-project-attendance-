package com.university.attendance.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {
    @Test
    void prefixesSpreadsheetFormulaCells() {
        String csv = CsvExporter.toCsv(List.of("value"),
                List.of(List.of(CsvExporter.cell("=HYPERLINK(\"http://example.com\")"))));

        assertTrue(csv.contains("'=HYPERLINK"), csv);
    }

    @Test
    void prefixesOtherDangerousLeadingCharacters() {
        assertEquals("'+100", CsvExporter.cell("+100"));
        assertEquals("'-100", CsvExporter.cell("-100"));
        assertEquals("'@SUM(A1)", CsvExporter.cell("@SUM(A1)"));
    }

    @Test
    void keepsOrdinaryAndNullCellsUnchanged() {
        assertEquals("Full name", CsvExporter.cell("Full name"));
        assertEquals("", CsvExporter.cell(null));
    }
}
