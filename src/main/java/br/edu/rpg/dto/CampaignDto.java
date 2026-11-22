package br.edu.rpg.dto;

import java.time.LocalDate;

public record CampaignDto(Long id, String name, String gameSystem, LocalDate startDate, Long gameMasterId) {
}
