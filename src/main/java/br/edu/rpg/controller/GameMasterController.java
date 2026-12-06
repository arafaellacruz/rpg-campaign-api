package br.edu.rpg.controller;

import br.edu.rpg.dto.GameMasterDto;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.GameMaster;
import br.edu.rpg.service.CampaignService;
import br.edu.rpg.service.CrudService;

public class GameMasterController extends CrudController<GameMaster, GameMasterDto> {

    private final CampaignService campaigns;

    public GameMasterController(CrudService<GameMaster> service, CampaignService campaigns) {
        super(service, "/game-masters", GameMasterDto.class);
        this.campaigns = campaigns;
    }

    @Override
    protected GameMasterDto toDto(GameMaster entity) {
        return DtoMapper.toDto(entity);
    }

    @Override
    protected GameMaster toModel(GameMasterDto dto) {
        return DtoMapper.toModel(dto);
    }

    @Override
    public void registerRoutes(Router router) {
        super.registerRoutes(router);
        router.get("/game-masters/{id}/campaigns", this::listCampaigns);
    }

    private void listCampaigns(RequestContext context) {
        context.json(200, campaigns.findByGameMaster(context.pathLong("id")).stream()
                .map(DtoMapper::toDto).toList());
    }
}
