package br.edu.rpg.dto;

public record ApiError(int status, String error, String message) {
}
