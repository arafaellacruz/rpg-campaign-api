package br.edu.rpg.http;

import br.edu.rpg.dto.ApiError;
import br.edu.rpg.exception.ConflictException;
import br.edu.rpg.exception.MethodNotAllowedException;
import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.exception.ValidationException;

final class ErrorHandler {

    private ErrorHandler() {
    }

    static void handle(RequestContext context, Exception exception) {
        ApiError error = switch (exception) {
            case ValidationException e -> new ApiError(400, "Bad Request", e.getMessage());
            case NotFoundException e -> new ApiError(404, "Not Found", e.getMessage());
            case MethodNotAllowedException e -> new ApiError(405, "Method Not Allowed", e.getMessage());
            case ConflictException e -> new ApiError(409, "Conflict", e.getMessage());
            default -> {
                exception.printStackTrace();
                yield new ApiError(500, "Internal Server Error", "Unexpected error");
            }
        };
        if (context.status() == 0) { // do not try to answer twice
            context.json(error.status(), error);
        }
    }
}
