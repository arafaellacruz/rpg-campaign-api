package br.edu.rpg.controller;

import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.model.BaseEntity;
import br.edu.rpg.service.CrudService;

public abstract class CrudController<T extends BaseEntity, D> implements Controller {

    private final CrudService<T, Long> service;
    private final String basePath;
    private final Class<D> dtoType;

    protected CrudController(CrudService<T, Long> service, String basePath, Class<D> dtoType) {
        this.service = service;
        this.basePath = basePath;
        this.dtoType = dtoType;
    }

    protected abstract D toDto(T entity);

    protected abstract T toModel(D dto);

    @Override
    public void registerRoutes(Router router) {
        router.get(basePath, this::list);
        router.post(basePath, this::create);
        router.get(basePath + "/{id}", this::read);
        router.put(basePath + "/{id}", this::update);
        router.delete(basePath + "/{id}", this::remove);
    }

    private void list(RequestContext context) {
        context.json(200, service.findAll().stream().map(this::toDto).toList());
    }

    private void create(RequestContext context) {
        T created = service.create(toModel(context.body(dtoType)));
        context.created(basePath + "/" + created.getId(), toDto(created));
    }

    private void read(RequestContext context) {
        context.json(200, toDto(service.findById(context.pathLong("id"))));
    }

    private void update(RequestContext context) {
        T updated = service.update(context.pathLong("id"), toModel(context.body(dtoType)));
        context.json(200, toDto(updated));
    }

    private void remove(RequestContext context) {
        service.delete(context.pathLong("id"));
        context.noContent();
    }
}
