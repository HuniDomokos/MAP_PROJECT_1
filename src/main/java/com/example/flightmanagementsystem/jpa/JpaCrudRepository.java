package com.example.flightmanagementsystem.jpa;

import com.example.flightmanagementsystem.repository.CrudRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * MySQL implementation of the shared CrudRepository interface, built on Spring Data JPA.
 *
 * T = the domain class the services work with (e.g. Airplane)
 * E = the JPA entity that is stored in the table (e.g. AirplaneEntity)
 *
 * All rows are loaded once at startup and kept in memory (like InFileRepository does).
 * Every save/delete is written to MySQL right away. This way the services keep working
 * with the same objects and their relation lists, exactly as in the other two modes.
 */
public class JpaCrudRepository<T, E> implements CrudRepository<T, String> {

    private final JpaRepository<E, String> jpa;
    private final Function<T, E> toEntity;
    private final Function<T, String> idOf;
    private final Map<String, T> cache = new LinkedHashMap<>();

    public JpaCrudRepository(JpaRepository<E, String> jpa,
                             Function<E, T> toDomain,
                             Function<T, E> toEntity,
                             Function<T, String> idOf) {
        this.jpa = jpa;
        this.toEntity = toEntity;
        this.idOf = idOf;
        for (E entity : jpa.findAll()) {
            T domain = toDomain.apply(entity);
            cache.put(idOf.apply(domain), domain);
        }
    }

    @Override
    public synchronized T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        String id = idOf.apply(entity);
        if (id == null) {
            throw new IllegalArgumentException("Entity id must not be null");
        }
        jpa.save(toEntity.apply(entity));   // INSERT or UPDATE in MySQL
        cache.put(id, entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(cache.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public synchronized boolean deleteById(String id) {
        if (id == null || !cache.containsKey(id)) {
            return false;
        }
        jpa.deleteById(id);                 // DELETE in MySQL (fails if a foreign key still points to it)
        cache.remove(id);
        return true;
    }
}
