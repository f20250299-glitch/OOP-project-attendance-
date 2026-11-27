package com.university.attendance.repository;

import com.university.attendance.model.Course;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies CSV write/read round trips with quoting-sensitive text. */
class CsvRoundTripTest {
    @Test
    void storesCommasAndQuotesWithoutCorruption(@TempDir Path dir) {
        DataStore store = new DataStore(dir);
        store.initialize();
        CourseRepository repository = new CourseRepository(store);
        Course original = new Course("c1", "CS,201", "Object \"Oriented\" Programming",
                3, "teacher-1", true);

        repository.save(original);

        DataStore reloadedStore = new DataStore(dir);
        reloadedStore.initialize();
        Optional<Course> loaded = new CourseRepository(reloadedStore).findById("c1");

        Course actual = loaded.orElseThrow();
        assertEquals(original.getId(), actual.getId());
        assertEquals(original.getCode(), actual.getCode());
        assertEquals(original.getName(), actual.getName());
        assertEquals(original.getCredits(), actual.getCredits());
        assertEquals(original.getTeacherId(), actual.getTeacherId());
        assertEquals(original.isActive(), actual.isActive());
    }

    @Test
    void readsRowsByHeaderNameWhenColumnsAreReordered(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("courses.csv"),
                "code,id,name,active,credits,teacherId\nCS201,c1,\"Object, Oriented\",true,3,teacher-9\n",
                StandardCharsets.UTF_8);

        DataStore store = new DataStore(dir);
        store.initialize();
        Course actual = new CourseRepository(store).findById("c1").orElseThrow();

        assertEquals("c1", actual.getId());
        assertEquals("CS201", actual.getCode());
        assertEquals("Object, Oriented", actual.getName());
        assertEquals(3, actual.getCredits());
        assertEquals("teacher-9", actual.getTeacherId());
        assertTrue(actual.isActive());
    }
}
