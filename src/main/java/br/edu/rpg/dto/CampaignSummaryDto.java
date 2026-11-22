package br.edu.rpg.dto;

public record CampaignSummaryDto(Long campaignId, String campaignName, int sessionCount, int totalPlayMinutes,
                                 int characterCount, long totalXpAwarded) {
}
