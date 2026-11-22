package br.edu.rpg.model;

public record CampaignSummary(Long campaignId, String campaignName, int sessionCount, int totalPlayMinutes,
                              int characterCount, long totalXpAwarded) {
}
