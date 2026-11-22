package br.edu.rpg.repository;

import br.edu.rpg.model.GameSession;

import java.util.List;

public interface GameSessionRepository extends Repository<GameSession, Long> {

    List<GameSession> findByCampaignId(Long campaignId);
}
