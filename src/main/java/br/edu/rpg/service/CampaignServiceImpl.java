package br.edu.rpg.service;

import br.edu.rpg.model.Campaign;
import br.edu.rpg.repository.CampaignRepository;
import br.edu.rpg.repository.GameMasterRepository;

import java.util.List;

public class CampaignServiceImpl extends AbstractCrudService<Campaign> implements CampaignService {

    private final CampaignRepository campaigns;
    private final GameMasterRepository gameMasters;

    public CampaignServiceImpl(CampaignRepository campaigns, GameMasterRepository gameMasters) {
        super(campaigns, "Campaign");
        this.campaigns = campaigns;
        this.gameMasters = gameMasters;
    }

    @Override
    protected void validateReferences(Campaign campaign) {
        ReferenceChecks.ensureReferenced(gameMasters, campaign.getGameMasterId(), "gameMasterId");
    }

    @Override
    public List<Campaign> findByGameMaster(Long gameMasterId) {
        ReferenceChecks.ensureExists(gameMasters, gameMasterId, "Game master");
        return campaigns.findByGameMasterId(gameMasterId);
    }
}
