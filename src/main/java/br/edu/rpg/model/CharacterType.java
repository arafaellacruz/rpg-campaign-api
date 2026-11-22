package br.edu.rpg.model;

public enum CharacterType {
    WARRIOR("Warrior"),
    MAGE("Mage"),
    ROGUE("Rogue");

    private final String label;

    CharacterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
