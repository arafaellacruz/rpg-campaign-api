package br.edu.rpg.controller;

import br.edu.rpg.dto.CampaignDto;
import br.edu.rpg.http.RequestContext;
import br.edu.rpg.http.Router;
import br.edu.rpg.mapper.DtoMapper;
import br.edu.rpg.model.Campaign;
import br.edu.rpg.service.CampaignReportService;
import br.edu.rpg.service.CampaignService;

public class CampaignController extends CrudController<Campaign, CampaignDto> {

    private final CampaignReportService reports;

    public CampaignController(CampaignService service, CampaignReportService reports) {
        super(service, "/campaigns", CampaignDto.class);
        this.reports = reports;
    }

    @Override
    protected CampaignDto toDto(Campaign entity) {
        return DtoMapper.toDto(entity);
    }

    @Override
    protected Campaign toModel(CampaignDto dto) {
        return DtoMapper.toModel(dto);
    }

    @Override
    public void registerRoutes(Router router) {
        super.registerRoutes(router);
        router.get("/campaigns/{id}/summary", this::summary);
        router.get("/campaigns/{id}/leaderboard", this::leaderboard);
    }

    private void summary(RequestContext context) {
        context.json(200, DtoMapper.toDto(reports.summarize(context.pathLong("id"))));
    }

    private void leaderboard(RequestContext context) {
        context.json(200, reports.leaderboard(context.pathLong("id")).stream().map(DtoMapper::toDto).toList());
    }
}
