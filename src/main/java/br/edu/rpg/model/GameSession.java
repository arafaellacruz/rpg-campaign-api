package br.edu.rpg.model;

import java.time.LocalDate;

public class GameSession extends BaseEntity {

    private Long campaignId;
    private int number;
    private LocalDate date;
    private String storySummary;
    private int durationMinutes;

    public GameSession(Long campaignId, int number, LocalDate date, String storySummary, int durationMinutes) {
        setCampaignId(campaignId);
        setNumber(number);
        setDate(date);
        setStorySummary(storySummary);
        setDurationMinutes(durationMinutes);
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(Long campaignId) {
        this.campaignId = Validate.required(campaignId, "campaignId");
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = Validate.atLeast(number, 1, "number");
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = Validate.required(date, "date");
    }

    public String getStorySummary() {
        return storySummary;
    }

    public void setStorySummary(String storySummary) {
        this.storySummary = Validate.optionalText(storySummary, "storySummary", 2000);
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = Validate.atLeast(durationMinutes, 1, "durationMinutes");
    }
}
