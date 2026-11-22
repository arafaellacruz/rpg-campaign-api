package br.edu.rpg.service;

import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.model.Campaign;
import br.edu.rpg.model.CampaignSummary;
import br.edu.rpg.model.CharacterRanking;
import br.edu.rpg.model.GameSession;
import br.edu.rpg.repository.CampaignRepository;
import br.edu.rpg.repository.GameSessionRepository;
import br.edu.rpg.repository.PlayerCharacterRepository;
import br.edu.rpg.repository.SessionParticipationRepository;

import java.util.List;

public class CampaignReportServiceImpl implements CampaignReportService {

    private final CampaignRepository campaigns;
    private final GameSessionRepository sessions;
    private final PlayerCharacterRepository characters;
    private final SessionParticipationRepository participations;

    public CampaignReportServiceImpl(CampaignRepository campaigns, GameSessionRepository sessions,
                                     PlayerCharacterRepository characters,
                                     SessionParticipationRepository participations) {
        this.campaigns = campaigns;
        this.sessions = sessions;
        this.characters = characters;
        this.participations = participations;
    }

    @Override
    public CampaignSummary summarize(Long campaignId) {
        Campaign campaign = campaigns.findById(campaignId)
                .orElseThrow(() -> new NotFoundException("Campaign " + campaignId + " not found"));
        List<GameSession> campaignSessions = sessions.findByCampaignId(campaignId);
        int totalMinutes = campaignSessions.stream().mapToInt(GameSession::getDurationMinutes).sum();
        long totalXp = participations.findLeaderboardByCampaignId(campaignId).stream()
                .mapToLong(CharacterRanking::totalXp).sum();
        int characterCount = characters.findByCampaignId(campaignId).size();
        return new CampaignSummary(campaign.getId(), campaign.getName(), campaignSessions.size(),
                totalMinutes, characterCount, totalXp);
    }

    @Override
    public List<CharacterRanking> leaderboard(Long campaignId) {
        ReferenceChecks.ensureExists(campaigns, campaignId, "Campaign");
        return participations.findLeaderboardByCampaignId(campaignId);
    }
}
