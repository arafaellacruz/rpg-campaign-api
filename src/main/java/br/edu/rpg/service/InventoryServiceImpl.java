package br.edu.rpg.service;

import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.model.InventoryEntry;
import br.edu.rpg.repository.InventoryRepository;
import br.edu.rpg.repository.ItemRepository;
import br.edu.rpg.repository.PlayerCharacterRepository;

import java.util.List;

public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventory;
    private final PlayerCharacterRepository characters;
    private final ItemRepository items;

    public InventoryServiceImpl(InventoryRepository inventory, PlayerCharacterRepository characters,
                                ItemRepository items) {
        this.inventory = inventory;
        this.characters = characters;
        this.items = items;
    }

    @Override
    public InventoryEntry add(InventoryEntry entry) {
        ReferenceChecks.ensureExists(characters, entry.getCharacterId(), "Character");
        ReferenceChecks.ensureReferenced(items, entry.getItemId(), "itemId");
        if (inventory.find(entry.getCharacterId(), entry.getItemId()).isPresent()) {
            throw new ConflictException("Character " + entry.getCharacterId() + " already has item "
                    + entry.getItemId() + " (use PUT to change the quantity)");
        }
        return inventory.insert(entry);
    }

    @Override
    public InventoryEntry update(InventoryEntry entry) {
        if (!inventory.update(entry)) {
            throw new NotFoundException("Character " + entry.getCharacterId() + " does not have item "
                    + entry.getItemId());
        }
        return entry;
    }

    @Override
    public void remove(Long characterId, Long itemId) {
        if (!inventory.delete(characterId, itemId)) {
            throw new NotFoundException("Character " + characterId + " does not have item " + itemId);
        }
    }

    @Override
    public List<InventoryEntry> findByCharacter(Long characterId) {
        ReferenceChecks.ensureExists(characters, characterId, "Character");
        return inventory.findByCharacterId(characterId);
    }
}
