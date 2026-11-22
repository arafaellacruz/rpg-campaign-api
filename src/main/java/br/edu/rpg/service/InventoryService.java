package br.edu.rpg.service;

import br.edu.rpg.model.InventoryEntry;

import java.util.List;

public interface InventoryService {

    InventoryEntry add(InventoryEntry entry);

    InventoryEntry update(InventoryEntry entry);

    void remove(Long characterId, Long itemId);

    List<InventoryEntry> findByCharacter(Long characterId);
}
