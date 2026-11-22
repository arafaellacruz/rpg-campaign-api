package br.edu.rpg.repository;

import br.edu.rpg.model.Campaign;

import java.util.List;

public interface CampaignRepository extends Repository<Campaign, Long> {

    List<Campaign> findByGameMasterId(Long gameMasterId);
}
