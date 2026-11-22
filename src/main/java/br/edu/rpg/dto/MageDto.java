package br.edu.rpg.dto;

public record MageDto(Long id, String name, int level, int hitPoints, String playerName, Long campaignId,
                      int manaPoints, String magicSchool) implements CharacterDto {
}
