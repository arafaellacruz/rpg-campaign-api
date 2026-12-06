package br.edu.rpg.service;

import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.model.BaseEntity;
import br.edu.rpg.repository.CrudRepository;

import java.util.List;

/** Generic CRUD flow. Subclasses override the hooks to add their own validations. */
public class CrudService<T extends BaseEntity> {

    private final CrudRepository<T> repository;
    private final String entityLabel;

    public CrudService(CrudRepository<T> repository, String entityLabel) {
        this.repository = repository;
        this.entityLabel = entityLabel;
    }

    protected void validateReferences(T entity) {
    }

    protected void validateUpdate(T current, T updated) {
    }

    public T create(T entity) {
        validateReferences(entity);
        entity.setId(null);
        return repository.save(entity);
    }

    public T findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(entityLabel + " " + id + " not found"));
    }

    public List<T> findAll() {
        return repository.findAll();
    }

    public T update(Long id, T entity) {
        T current = findById(id); // 404 when it does not exist
        validateReferences(entity);
        validateUpdate(current, entity);
        entity.setId(id);
        return repository.save(entity);
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException(entityLabel + " " + id + " not found");
        }
    }
}
