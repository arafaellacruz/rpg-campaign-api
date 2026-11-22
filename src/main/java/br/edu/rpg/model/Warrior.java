package br.edu.rpg.model;

public final class Warrior extends PlayerCharacter {

    private static final int ARMED_BONUS = 5;

    private int strength;
    private String equippedWeapon;

    public Warrior(String name, int level, int hitPoints, String playerName, Long campaignId,
                   int strength, String equippedWeapon) {
        super(name, level, hitPoints, playerName, campaignId);
        setStrength(strength);
        setEquippedWeapon(equippedWeapon);
    }

    @Override
    public CharacterType getType() {
        return CharacterType.WARRIOR;
    }

    @Override
    public int calculateDamage() {
        int weaponBonus = equippedWeapon == null ? 0 : ARMED_BONUS;
        return strength * 2 + getLevel() * 3 + weaponBonus;
    }

    @Override
    public String specialAbility() {
        return "Power Strike";
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = Validate.atLeast(strength, 0, "strength");
    }

    public String getEquippedWeapon() {
        return equippedWeapon;
    }

    public void setEquippedWeapon(String equippedWeapon) {
        this.equippedWeapon = Validate.optionalText(equippedWeapon, "equippedWeapon", 100);
    }
}
