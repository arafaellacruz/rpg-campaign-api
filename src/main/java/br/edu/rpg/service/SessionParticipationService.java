package br.edu.rpg.service;

import br.edu.rpg.model.SessionParticipation;

import java.util.List;

public interface SessionParticipationService {

    SessionParticipation add(SessionParticipation participation);

    SessionParticipation update(SessionParticipation participation);

    void remove(Long sessionId, Long characterId);

    List<SessionParticipation> findBySession(Long sessionId);

    List<SessionParticipation> findByCharacter(Long characterId);
}
