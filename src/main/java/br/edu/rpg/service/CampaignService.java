package br.edu.rpg.service;

import br.edu.rpg.model.Campaign;

import java.util.List;

public interface CampaignService extends CrudService<Campaign, Long> {

    List<Campaign> findByGameMaster(Long gameMasterId);
}
