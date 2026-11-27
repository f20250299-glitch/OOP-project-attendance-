package com.university.attendance.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataStoreUpdateTest {
    @Test
    void updateSupportsMutableRowLists(@TempDir Path dir) {
        DataStore store = new DataStore(dir);
        store.initialize();

        Map<String, String> row = new LinkedHashMap<>();
        row.put("id", "c1");
        row.put("code", "CS101");
        row.put("name", "Intro");
        row.put("credits", "3");
        row.put("teacherId", "teacher-1");
        row.put("active", "true");

        store.update(CsvFile.COURSES, current -> {
            current.add(row);
            return current;
        });

        assertEquals(1, new CourseRepository(store).findAll().size());
    }
}
