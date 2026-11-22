package br.edu.rpg.model;

public class InventoryEntry {

    private Long characterId;
    private Long itemId;
    private int quantity;
    private boolean equipped;

    public InventoryEntry(Long characterId, Long itemId, int quantity, boolean equipped) {
        setCharacterId(characterId);
        setItemId(itemId);
        setQuantity(quantity);
        this.equipped = equipped;
    }

    public Long getCharacterId() {
        return characterId;
    }

    public void setCharacterId(Long characterId) {
        this.characterId = Validate.required(characterId, "characterId");
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = Validate.required(itemId, "itemId");
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Validate.atLeast(quantity, 1, "quantity");
    }

    public boolean isEquipped() {
        return equipped;
    }

    public void setEquipped(boolean equipped) {
        this.equipped = equipped;
    }
}
