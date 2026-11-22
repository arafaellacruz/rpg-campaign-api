package br.edu.rpg.repository;

import br.edu.rpg.model.CharacterRanking;
import br.edu.rpg.model.SessionParticipation;

import java.util.List;
import java.util.Optional;

/** The key of this table is composite (session + character), so it does not extend the generic Repository. */
public interface SessionParticipationRepository {

    SessionParticipation insert(SessionParticipation participation);

    boolean update(SessionParticipation participation);

    Optional<SessionParticipation> find(Long sessionId, Long characterId);

    List<SessionParticipation> findBySessionId(Long sessionId);

    List<SessionParticipation> findByCharacterId(Long characterId);

    boolean delete(Long sessionId, Long characterId);

    /** Total XP and attended sessions per character of a campaign, best first. */
    List<CharacterRanking> findLeaderboardByCampaignId(Long campaignId);
}
