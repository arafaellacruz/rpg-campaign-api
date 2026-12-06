package br.edu.rpg.service;

import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.model.PlayerCharacter;
import br.edu.rpg.repository.CampaignRepository;
import br.edu.rpg.repository.PlayerCharacterRepository;
import br.edu.rpg.repository.SessionParticipationRepository;

import java.util.List;

public class PlayerCharacterService extends CrudService<PlayerCharacter> {

    private final PlayerCharacterRepository characters;
    private final CampaignRepository campaigns;
    private final SessionParticipationRepository participations;

    public PlayerCharacterService(PlayerCharacterRepository characters, CampaignRepository campaigns,
                                  SessionParticipationRepository participations) {
        super(characters, "Character");
        this.characters = characters;
        this.campaigns = campaigns;
        this.participations = participations;
    }

    @Override
    protected void validateReferences(PlayerCharacter character) {
        ReferenceChecks.ensureReferenced(campaigns, character.getCampaignId(), "campaignId");
    }

    @Override
    protected void validateUpdate(PlayerCharacter current, PlayerCharacter updated) {
        boolean campaignChanged = !current.getCampaignId().equals(updated.getCampaignId());
        if (campaignChanged && !participations.findByCharacterId(current.getId()).isEmpty()) {
            throw new ConflictException("Character " + current.getId()
                    + " already played sessions of campaign " + current.getCampaignId() + " and cannot change campaign");
        }
    }

    public List<PlayerCharacter> findByCampaign(Long campaignId) {
        ReferenceChecks.ensureExists(campaigns, campaignId, "Campaign");
        return characters.findByCampaignId(campaignId);
    }
}
