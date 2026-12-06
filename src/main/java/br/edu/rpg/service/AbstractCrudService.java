package br.edu.rpg.service;

import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.model.BaseEntity;
import br.edu.rpg.repository.CrudRepository;

import java.util.List;

public abstract class AbstractCrudService<T extends BaseEntity> implements CrudService<T, Long> {

    private final CrudRepository<T> repository;
    private final String entityLabel;

    protected AbstractCrudService(CrudRepository<T> repository, String entityLabel) {
        this.repository = repository;
        this.entityLabel = entityLabel;
    }

    protected void validateReferences(T entity) {
    }

    protected void validateUpdate(T current, T updated) {
    }

    @Override
    public T create(T entity) {
        validateReferences(entity);
        entity.setId(null);
        return repository.save(entity);
    }

    @Override
    public T findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(entityLabel + " " + id + " not found"));
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public T update(Long id, T entity) {
        T current = findById(id); // 404 when it does not exist
        validateReferences(entity);
        validateUpdate(current, entity);
        entity.setId(id);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException(entityLabel + " " + id + " not found");
        }
    }
}
