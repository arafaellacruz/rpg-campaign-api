package br.edu.rpg.model;

import br.edu.rpg.exception.ValidationException;

public final class Validate {

    private Validate() {
    }

    public static String requiredText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(field + " must have at most " + maxLength + " characters");
        }
        return trimmed;
    }

    public static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requiredText(value, field, maxLength);
    }

    public static int atLeast(int value, int minimum, String field) {
        if (value < minimum) {
            throw new ValidationException(field + " must be at least " + minimum);
        }
        return value;
    }

    public static <T> T required(T value, String field) {
        if (value == null) {
            throw new ValidationException(field + " is required");
        }
        return value;
    }
}
