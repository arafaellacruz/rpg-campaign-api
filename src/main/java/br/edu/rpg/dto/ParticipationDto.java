package br.edu.rpg.dto;

/** Wrapper types so a missing field can be told apart from zero/false (defaults are applied in the mapper). */
public record ParticipationDto(Long sessionId, Long characterId, Integer xpEarned, Boolean attended) {
}
