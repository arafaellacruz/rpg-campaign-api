package br.edu.rpg.service;

import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.model.GameSession;
import br.edu.rpg.repository.CampaignRepository;
import br.edu.rpg.repository.GameSessionRepository;
import br.edu.rpg.repository.SessionParticipationRepository;

import java.util.List;

public class GameSessionService extends CrudService<GameSession> {

    private final GameSessionRepository sessions;
    private final CampaignRepository campaigns;
    private final SessionParticipationRepository participations;

    public GameSessionService(GameSessionRepository sessions, CampaignRepository campaigns,
                              SessionParticipationRepository participations) {
        super(sessions, "Session");
        this.sessions = sessions;
        this.campaigns = campaigns;
        this.participations = participations;
    }

    @Override
    protected void validateReferences(GameSession session) {
        ReferenceChecks.ensureReferenced(campaigns, session.getCampaignId(), "campaignId");
    }

    @Override
    protected void validateUpdate(GameSession current, GameSession updated) {
        boolean campaignChanged = !current.getCampaignId().equals(updated.getCampaignId());
        if (campaignChanged && !participations.findBySessionId(current.getId()).isEmpty()) {
            throw new ConflictException("Session " + current.getId()
                    + " already has participations and cannot change campaign");
        }
    }

    public List<GameSession> findByCampaign(Long campaignId) {
        ReferenceChecks.ensureExists(campaigns, campaignId, "Campaign");
        return sessions.findByCampaignId(campaignId);
    }
}
