package br.edu.rpg.dto;

public record WarriorDto(Long id, String name, int level, int hitPoints, String playerName, Long campaignId,
                         int strength, String equippedWeapon) implements CharacterDto {
}
