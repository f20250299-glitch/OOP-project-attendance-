package com.university.attendance.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

/** Shared CSV mapping, read-through cache and write-through behaviour. */
public abstract class CsvRepository<T> implements Repository<T> {
    protected final DataStore store;
    private final CsvFile file;

    protected CsvRepository(DataStore store, CsvFile file) {
        this.store = store;
        this.file = file;
    }

    protected abstract String idOf(T entity);

    protected abstract Map<String, String> toRow(T entity);

    protected abstract T fromRow(Map<String, String> row);

    /** Returns a mutable copy of the raw rows. */
    protected List<Map<String, String>> rows() {
        return new ArrayList<>(store.read(file));
    }

    /** Replaces the raw rows for this repository. */
    protected void writeRows(List<Map<String, String>> newRows) {
        store.write(file, newRows);
    }

    protected void updateRows(UnaryOperator<List<Map<String, String>>> updater) {
        store.update(file, updater);
    }

    protected Map<String, String> toStorableRow(T entity) {
        Map<String, String> row = new LinkedHashMap<>(toRow(entity));
        file.headers().forEach(header -> row.putIfAbsent(header, ""));
        return row;
    }

    protected String rowId(Map<String, String> row) {
        return row.get(file.headers().get(0));
    }

    @Override
    public List<T> findAll() {
        return rows().stream().map(this::fromRow).toList();
    }

    @Override
    public Optional<T> findById(String id) {
        return rows().stream()
                .filter(row -> id.equals(rowId(row)))
                .map(this::fromRow)
                .findFirst();
    }

    @Override
    public T save(T entity) {
        String id = idOf(entity);
        updateRows(current -> {
            current.removeIf(row -> id.equals(rowId(row)));
            current.add(toStorableRow(entity));
            return current;
        });
        return entity;
    }

    @Override
    public void saveAll(List<T> entities) {
        updateRows(current -> {
            for (T entity : entities) {
                String id = idOf(entity);
                current.removeIf(row -> id.equals(rowId(row)));
                current.add(toStorableRow(entity));
            }
            return current;
        });
    }

    @Override
    public void deleteById(String id) {
        updateRows(current -> {
            current.removeIf(row -> id.equals(rowId(row)));
            return current;
        });
    }
}
