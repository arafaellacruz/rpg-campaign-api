package br.edu.rpg.model;

public class Item extends BaseEntity {

    private String name;
    private String type;
    private String rarity;
    private int goldValue;

    public Item(String name, String type, String rarity, int goldValue) {
        setName(name);
        setType(type);
        setRarity(rarity);
        setGoldValue(goldValue);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validate.requiredText(name, "name", 100);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = Validate.requiredText(type, "type", 50);
    }

    public String getRarity() {
        return rarity;
    }

    public void setRarity(String rarity) {
        this.rarity = Validate.requiredText(rarity, "rarity", 50);
    }

    public int getGoldValue() {
        return goldValue;
    }

    public void setGoldValue(int goldValue) {
        this.goldValue = Validate.atLeast(goldValue, 0, "goldValue");
    }
}
