package br.edu.rpg.dto;

public record DamageDto(Long characterId, String name, String type, int damage, String specialAbility,
                        String description) {
}
