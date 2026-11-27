package com.university.attendance.repository;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.university.attendance.exception.StorageException;
import com.university.attendance.util.AppLogger;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.UnaryOperator;

/** Singleton-style in-memory store backed by safely written CSV files. */
@Component
public class DataStore {
    private final Path dataDirectory;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, List<Map<String, String>>> rows = new LinkedHashMap<>();
    private boolean fresh;

    @Autowired
    public DataStore(@Value("${DATA_DIR:./data}") String dataDirectory) {
        this(Path.of(dataDirectory));
    }

    public DataStore(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    /** Loads every CSV into memory and creates missing files with headers. */
    @PostConstruct
    public void initialize() {
        lock.writeLock().lock();
        try {
            Files.createDirectories(dataDirectory);
            Files.createDirectories(dataDirectory.resolve("backups"));
            fresh = true;
            for (CsvFile file : CsvFile.values()) {
                Path path = pathOf(file);
                if (!Files.exists(path)) {
                    writeFile(path, file.headers(), List.of());
                } else if (countDataRows(path) > 0) {
                    fresh = false;
                }
                rows.put(file.fileName(), readFile(path, file.headers()));
            }
        } catch (IOException ex) {
            throw new StorageException("Unable to initialise CSV storage.", ex);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /** Returns true when no seed data existed on first startup. */
    public boolean isFresh() {
        return fresh;
    }

    /** Returns the configured data directory. */
    public Path dataDirectory() {
        return dataDirectory;
    }

    /** Returns the path of a known CSV file. */
    public Path pathOf(CsvFile file) {
        return dataDirectory.resolve(file.fileName());
    }

    /** Returns a defensive copy of rows for a CSV file. */
    public List<Map<String, String>> read(CsvFile file) {
        lock.readLock().lock();
        try {
            return rows.getOrDefault(file.fileName(), List.of()).stream()
                    .map(LinkedHashMap::new)
                    .map(map -> (Map<String, String>) map)
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    /** Replaces all rows for a CSV file and writes them safely to disk. */
    public void write(CsvFile file, List<Map<String, String>> newRows) {
        lock.writeLock().lock();
        try {
            List<Map<String, String>> copy = newRows.stream()
                    .map(LinkedHashMap::new)
                    .map(map -> (Map<String, String>) map)
                    .toList();
            writeFile(pathOf(file), file.headers(), copy);
            rows.put(file.fileName(), copy);
            fresh = false;
        } catch (IOException ex) {
            throw new StorageException("Unable to write " + file.fileName(), ex);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void update(CsvFile file, UnaryOperator<List<Map<String, String>>> updater) {
        lock.writeLock().lock();
        try {
            List<Map<String, String>> current = new ArrayList<>();
            for (Map<String, String> row : rows.getOrDefault(file.fileName(), List.of())) {
                current.add(new LinkedHashMap<>(row));
            }
            List<Map<String, String>> next = updater.apply(current);
            List<Map<String, String>> copy = next.stream()
                    .map(LinkedHashMap::new)
                    .map(map -> (Map<String, String>) map)
                    .toList();
            writeFile(pathOf(file), file.headers(), copy);
            rows.put(file.fileName(), copy);
            fresh = false;
        } catch (IOException ex) {
            throw new StorageException("Unable to update " + file.fileName(), ex);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /** Returns all CSV file definitions. */
    public List<CsvFile> files() {
        return List.of(CsvFile.values());
    }

    private long countDataRows(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return reader.lines().count() > 1 ? 1 : 0;
        }
    }

    private List<Map<String, String>> readFile(Path path, List<String> headers) throws IOException {
        List<Map<String, String>> result = new ArrayList<>();
        try (CSVReader reader = new CSVReader(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            String[] header;
            try {
                header = reader.readNext();
            } catch (CsvValidationException ex) {
                throw new StorageException("Invalid CSV header in " + path.getFileName(), ex);
            }
            if (header == null) {
                return result;
            }
            Map<String, Integer> positions = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                positions.putIfAbsent(header[i].trim(), i);
            }
            if (headers.stream().noneMatch(positions::containsKey)) {
                throw new StorageException("Unrecognised CSV header in " + path.getFileName());
            }
            while (true) {
                String[] next;
                try {
                    next = reader.readNext();
                } catch (CsvValidationException ex) {
                    throw new StorageException("Invalid CSV content in " + path.getFileName(), ex);
                }
                if (next == null) {
                    break;
                }
                if (next.length == 0 || String.join("", next).isBlank()) {
                    continue;
                }
                Map<String, String> row = new LinkedHashMap<>();
                for (String name : headers) {
                    Integer index = positions.get(name);
                    row.put(name, index != null && index < next.length ? next[index] : "");
                }
                result.add(row);
            }
        }
        return result;
    }

    private void writeFile(Path path, List<String> headers, List<Map<String, String>> data) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Files.createTempFile(parent == null ? Path.of(".") : parent,
                path.getFileName().toString(), ".tmp");
        try (CSVWriter writer = new CSVWriter(Files.newBufferedWriter(temp, StandardCharsets.UTF_8))) {
            writer.writeNext(headers.toArray(String[]::new));
            for (Map<String, String> row : data) {
                String[] line = headers.stream()
                        .map(header -> row.getOrDefault(header, ""))
                        .map(value -> value == null ? "" : value)
                        .toArray(String[]::new);
                writer.writeNext(line);
            }
        }
        try {
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                AppLogger.warn("Could not remove temporary CSV file " + temp.getFileName());
            }
        }
    }
}
