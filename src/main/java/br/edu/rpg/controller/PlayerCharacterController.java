package br.edu.rpg.controller;

import br.edu.rpg.dto.CharacterDto;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.PlayerCharacter;
import br.edu.rpg.service.PlayerCharacterService;

public class PlayerCharacterController extends CrudController<PlayerCharacter, CharacterDto> {

    private final PlayerCharacterService service;

    public PlayerCharacterController(PlayerCharacterService service) {
        super(service, "/characters", CharacterDto.class);
        this.service = service;
    }

    @Override
    protected CharacterDto toDto(PlayerCharacter entity) {
        return DtoMapper.toDto(entity);
    }

    @Override
    protected PlayerCharacter toModel(CharacterDto dto) {
        return DtoMapper.toModel(dto);
    }

    @Override
    public void registerRoutes(Router router) {
        super.registerRoutes(router);
        router.get("/characters/{id}/damage", this::damage);
        router.get("/campaigns/{campaignId}/characters", this::listByCampaign);
    }

    private void damage(RequestContext context) {
        PlayerCharacter character = service.findById(context.pathLong("id"));
        context.json(200, DtoMapper.toDamageDto(character));
    }

    private void listByCampaign(RequestContext context) {
        context.json(200, service.findByCampaign(context.pathLong("campaignId")).stream()
                .map(DtoMapper::toDto).toList());
    }
}
