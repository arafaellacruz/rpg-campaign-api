package br.edu.rpg.controller;

import br.edu.rpg.dto.ParticipationDto;
import br.edu.rpg.exception.ValidationException;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.SessionParticipation;
import br.edu.rpg.service.SessionParticipationService;

public class ParticipationController implements Controller {

    private final SessionParticipationService service;

    public ParticipationController(SessionParticipationService service) {
        this.service = service;
    }

    @Override
    public void registerRoutes(Router router) {
        router.get("/sessions/{sessionId}/participations", this::listBySession);
        router.post("/sessions/{sessionId}/participations", this::add);
        router.put("/sessions/{sessionId}/participations/{characterId}", this::update);
        router.delete("/sessions/{sessionId}/participations/{characterId}", this::remove);
        router.get("/characters/{characterId}/participations", this::listByCharacter);
    }

    private void listBySession(RequestContext context) {
        context.json(200, service.findBySession(context.pathLong("sessionId")).stream()
                .map(DtoMapper::toDto).toList());
    }

    private void listByCharacter(RequestContext context) {
        context.json(200, service.findByCharacter(context.pathLong("characterId")).stream()
                .map(DtoMapper::toDto).toList());
    }

    private void add(RequestContext context) {
        Long sessionId = context.pathLong("sessionId");
        ParticipationDto body = context.body(ParticipationDto.class);
        if (body.characterId() == null) {
            throw new ValidationException("characterId is required");
        }
        SessionParticipation created = service.add(DtoMapper.toModel(sessionId, body.characterId(), body));
        context.created("/sessions/" + sessionId + "/participations/" + body.characterId(), DtoMapper.toDto(created));
    }

    private void update(RequestContext context) {
        Long sessionId = context.pathLong("sessionId");
        Long characterId = context.pathLong("characterId");
        SessionParticipation updated = service.update(
                DtoMapper.toModel(sessionId, characterId, context.body(ParticipationDto.class)));
        context.json(200, DtoMapper.toDto(updated));
    }

    private void remove(RequestContext context) {
        service.remove(context.pathLong("sessionId"), context.pathLong("characterId"));
        context.noContent();
    }
}
