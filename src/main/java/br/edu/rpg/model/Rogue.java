package br.edu.rpg.model;

public final class Rogue extends PlayerCharacter {

    private int stealthPoints;

    public Rogue(String name, int level, int hitPoints, String playerName, Long campaignId, int stealthPoints) {
        super(name, level, hitPoints, playerName, campaignId);
        setStealthPoints(stealthPoints);
    }

    @Override
    public CharacterType getType() {
        return CharacterType.ROGUE;
    }

    @Override
    public int calculateDamage() {
        return getLevel() * 3 + stealthPoints * 3;
    }

    @Override
    public String specialAbility() {
        return "Sneak Attack";
    }

    public int getStealthPoints() {
        return stealthPoints;
    }

    public void setStealthPoints(int stealthPoints) {
        this.stealthPoints = Validate.atLeast(stealthPoints, 0, "stealthPoints");
    }
}
