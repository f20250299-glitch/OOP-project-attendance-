package com.university.attendance.repository;

import java.util.List;
import java.util.Optional;

/** Generic CRUD contract implemented by all CSV repositories. */
public interface Repository<T> {
    List<T> findAll();

    Optional<T> findById(String id);

    T save(T entity);

    void saveAll(List<T> entities);

    void deleteById(String id);
}
