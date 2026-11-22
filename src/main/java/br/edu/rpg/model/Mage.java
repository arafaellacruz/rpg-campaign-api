package br.edu.rpg.model;

public final class Mage extends PlayerCharacter {

    private int manaPoints;
    private String magicSchool;

    public Mage(String name, int level, int hitPoints, String playerName, Long campaignId,
                int manaPoints, String magicSchool) {
        super(name, level, hitPoints, playerName, campaignId);
        setManaPoints(manaPoints);
        setMagicSchool(magicSchool);
    }

    @Override
    public CharacterType getType() {
        return CharacterType.MAGE;
    }

    @Override
    public int calculateDamage() {
        return getLevel() * 4 + manaPoints / 2;
    }

    @Override
    public String specialAbility() {
        return "Arcane Blast (" + magicSchool + ")";
    }

    public int getManaPoints() {
        return manaPoints;
    }

    public void setManaPoints(int manaPoints) {
        this.manaPoints = Validate.atLeast(manaPoints, 0, "manaPoints");
    }

    public String getMagicSchool() {
        return magicSchool;
    }

    public void setMagicSchool(String magicSchool) {
        this.magicSchool = Validate.requiredText(magicSchool, "magicSchool", 100);
    }
}
