package br.edu.rpg.repository;

import br.edu.rpg.model.PlayerCharacter;

import java.util.List;

public interface PlayerCharacterRepository extends Repository<PlayerCharacter, Long> {

    List<PlayerCharacter> findByCampaignId(Long campaignId);
}
