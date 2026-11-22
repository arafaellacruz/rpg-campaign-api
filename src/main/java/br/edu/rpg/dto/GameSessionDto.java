package br.edu.rpg.dto;

import java.time.LocalDate;

public record GameSessionDto(Long id, Long campaignId, int number, LocalDate date, String storySummary,
                             int durationMinutes) {
}
