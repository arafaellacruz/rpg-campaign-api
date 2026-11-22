package br.edu.rpg.service;

import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.exception.ValidationException;
import br.edu.rpg.model.GameSession;
import br.edu.rpg.model.PlayerCharacter;
import br.edu.rpg.model.SessionParticipation;
import br.edu.rpg.repository.GameSessionRepository;
import br.edu.rpg.repository.PlayerCharacterRepository;
import br.edu.rpg.repository.SessionParticipationRepository;

import java.util.List;

public class SessionParticipationServiceImpl implements SessionParticipationService {

    private final SessionParticipationRepository participations;
    private final GameSessionRepository sessions;
    private final PlayerCharacterRepository characters;

    public SessionParticipationServiceImpl(SessionParticipationRepository participations,
                                           GameSessionRepository sessions,
                                           PlayerCharacterRepository characters) {
        this.participations = participations;
        this.sessions = sessions;
        this.characters = characters;
    }

    @Override
    public SessionParticipation add(SessionParticipation participation) {
        GameSession session = sessions.findById(participation.getSessionId())
                .orElseThrow(() -> new NotFoundException("Session " + participation.getSessionId() + " not found"));
        PlayerCharacter character = characters.findById(participation.getCharacterId())
                .orElseThrow(() -> new ValidationException(
                        "characterId " + participation.getCharacterId() + " does not exist"));

        // Business rule: a character can only play sessions of its own campaign.
        if (!character.getCampaignId().equals(session.getCampaignId())) {
            throw new ValidationException("Character " + character.getId() + " belongs to campaign "
                    + character.getCampaignId() + " but session " + session.getId()
                    + " belongs to campaign " + session.getCampaignId());
        }
        if (participations.find(session.getId(), character.getId()).isPresent()) {
            throw new ConflictException("Character " + character.getId()
                    + " is already registered in session " + session.getId());
        }
        return participations.insert(participation);
    }

    @Override
    public SessionParticipation update(SessionParticipation participation) {
        if (!participations.update(participation)) {
            throw new NotFoundException("Character " + participation.getCharacterId()
                    + " does not participate in session " + participation.getSessionId());
        }
        return participation;
    }

    @Override
    public void remove(Long sessionId, Long characterId) {
        if (!participations.delete(sessionId, characterId)) {
            throw new NotFoundException("Character " + characterId + " does not participate in session " + sessionId);
        }
    }

    @Override
    public List<SessionParticipation> findBySession(Long sessionId) {
        ReferenceChecks.ensureExists(sessions, sessionId, "Session");
        return participations.findBySessionId(sessionId);
    }

    @Override
    public List<SessionParticipation> findByCharacter(Long characterId) {
        ReferenceChecks.ensureExists(characters, characterId, "Character");
        return participations.findByCharacterId(characterId);
    }
}
