package br.edu.rpg.controller;

import br.edu.rpg.dto.InventoryEntryDto;
import br.edu.rpg.exception.ValidationException;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.InventoryEntry;
import br.edu.rpg.service.InventoryService;

public class InventoryController implements Controller {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @Override
    public void registerRoutes(Router router) {
        router.get("/characters/{characterId}/inventory", this::list);
        router.post("/characters/{characterId}/inventory", this::add);
        router.put("/characters/{characterId}/inventory/{itemId}", this::update);
        router.delete("/characters/{characterId}/inventory/{itemId}", this::remove);
    }

    private void list(RequestContext context) {
        context.json(200, service.findByCharacter(context.pathLong("characterId")).stream()
                .map(DtoMapper::toDto).toList());
    }

    private void add(RequestContext context) {
        Long characterId = context.pathLong("characterId");
        InventoryEntryDto body = context.body(InventoryEntryDto.class);
        if (body.itemId() == null) {
            throw new ValidationException("itemId is required");
        }
        InventoryEntry created = service.add(DtoMapper.toModel(characterId, body.itemId(), body));
        context.created("/characters/" + characterId + "/inventory/" + body.itemId(), DtoMapper.toDto(created));
    }

    private void update(RequestContext context) {
        Long characterId = context.pathLong("characterId");
        Long itemId = context.pathLong("itemId");
        InventoryEntry updated = service.update(
                DtoMapper.toModel(characterId, itemId, context.body(InventoryEntryDto.class)));
        context.json(200, DtoMapper.toDto(updated));
    }

    private void remove(RequestContext context) {
        service.remove(context.pathLong("characterId"), context.pathLong("itemId"));
        context.noContent();
    }
}
