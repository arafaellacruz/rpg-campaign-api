package br.edu.rpg.dto;

public record InventoryEntryDto(Long characterId, Long itemId, Integer quantity, Boolean equipped) {
}
