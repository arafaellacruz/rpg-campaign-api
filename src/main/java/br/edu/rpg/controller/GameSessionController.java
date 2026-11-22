package br.edu.rpg.controller;

import br.edu.rpg.dto.GameSessionDto;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.GameSession;
import br.edu.rpg.service.GameSessionService;

public class GameSessionController extends CrudController<GameSession, GameSessionDto> {

    private final GameSessionService service;

    public GameSessionController(GameSessionService service) {
        super(service, "/sessions", GameSessionDto.class);
        this.service = service;
    }

    @Override
    protected GameSessionDto toDto(GameSession entity) {
        return DtoMapper.toDto(entity);
    }

    @Override
    protected GameSession toModel(GameSessionDto dto) {
        return DtoMapper.toModel(dto);
    }

    @Override
    public void registerRoutes(Router router) {
        super.registerRoutes(router);
        router.get("/campaigns/{campaignId}/sessions", this::listByCampaign);
        router.post("/campaigns/{campaignId}/sessions", this::createInCampaign);
    }

    private void listByCampaign(RequestContext context) {
        context.json(200, service.findByCampaign(context.pathLong("campaignId")).stream()
                .map(DtoMapper::toDto).toList());
    }

    private void createInCampaign(RequestContext context) {
        Long campaignId = context.pathLong("campaignId");
        GameSessionDto body = context.body(GameSessionDto.class);
        GameSessionDto withCampaign = new GameSessionDto(null, campaignId, body.number(), body.date(),
                body.storySummary(), body.durationMinutes());
        GameSession created = service.create(DtoMapper.toModel(withCampaign));
        context.created("/sessions/" + created.getId(), DtoMapper.toDto(created));
    }
}
