package br.edu.rpg.repository;

import br.edu.rpg.model.InventoryEntry;

import java.util.List;
import java.util.Optional;

/** The key of this table is composite (character + item), so it does not extend the generic Repository. */
public interface InventoryRepository {

    InventoryEntry insert(InventoryEntry entry);

    boolean update(InventoryEntry entry);

    Optional<InventoryEntry> find(Long characterId, Long itemId);

    List<InventoryEntry> findByCharacterId(Long characterId);

    boolean delete(Long characterId, Long itemId);
}
