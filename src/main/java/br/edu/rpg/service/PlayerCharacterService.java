package br.edu.rpg.service;

import br.edu.rpg.model.PlayerCharacter;

import java.util.List;

public interface PlayerCharacterService extends CrudService<PlayerCharacter, Long> {

    List<PlayerCharacter> findByCampaign(Long campaignId);
}
