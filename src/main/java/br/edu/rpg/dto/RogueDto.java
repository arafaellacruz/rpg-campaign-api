package br.edu.rpg.dto;

public record RogueDto(Long id, String name, int level, int hitPoints, String playerName, Long campaignId,
                       int stealthPoints) implements CharacterDto {
}
