package br.edu.rpg.service;

import br.edu.rpg.model.GameSession;

import java.util.List;

public interface GameSessionService extends CrudService<GameSession, Long> {

    List<GameSession> findByCampaign(Long campaignId);
}
