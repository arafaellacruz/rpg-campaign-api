package br.edu.rpg.model;

public abstract sealed class PlayerCharacter extends BaseEntity permits Warrior, Mage, Rogue {

    private String name;
    private int level;
    private int hitPoints;
    private String playerName;
    private Long campaignId;

    protected PlayerCharacter(String name, int level, int hitPoints, String playerName, Long campaignId) {
        setName(name);
        setLevel(level);
        setHitPoints(hitPoints);
        setPlayerName(playerName);
        setCampaignId(campaignId);
    }

    public abstract CharacterType getType();

    public abstract int calculateDamage();

    public abstract String specialAbility();

    public String describe() {
        return "%s, level %d %s (special ability: %s)".formatted(name, level, getType().getLabel(), specialAbility());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validate.requiredText(name, "name", 100);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Validate.atLeast(level, 1, "level");
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public void setHitPoints(int hitPoints) {
        this.hitPoints = Validate.atLeast(hitPoints, 0, "hitPoints");
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = Validate.requiredText(playerName, "playerName", 100);
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(Long campaignId) {
        this.campaignId = Validate.required(campaignId, "campaignId");
    }
}
