package br.edu.rpg.model;

import java.time.LocalDate;

public class Campaign extends BaseEntity {

    private String name;
    private String gameSystem;
    private LocalDate startDate;
    private Long gameMasterId;

    public Campaign(String name, String gameSystem, LocalDate startDate, Long gameMasterId) {
        setName(name);
        setGameSystem(gameSystem);
        setStartDate(startDate);
        setGameMasterId(gameMasterId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validate.requiredText(name, "name", 150);
    }

    public String getGameSystem() {
        return gameSystem;
    }

    public void setGameSystem(String gameSystem) {
        this.gameSystem = Validate.requiredText(gameSystem, "gameSystem", 100);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = Validate.required(startDate, "startDate");
    }

    public Long getGameMasterId() {
        return gameMasterId;
    }

    public void setGameMasterId(Long gameMasterId) {
        this.gameMasterId = Validate.required(gameMasterId, "gameMasterId");
    }
}
