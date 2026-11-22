package br.edu.rpg.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {

    /** Inserts when the entity has no id yet, updates otherwise. Returns the saved entity. */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);

    boolean existsById(ID id);
}
