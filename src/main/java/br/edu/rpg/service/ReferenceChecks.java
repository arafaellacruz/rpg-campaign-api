package br.edu.rpg.service;

import br.edu.rpg.exception.NotFoundException;
import br.edu.rpg.exception.ValidationException;
import br.edu.rpg.repository.CrudRepository;

final class ReferenceChecks {

    private ReferenceChecks() {
    }

    /** The resource identified by the URL path must exist, otherwise the answer is 404. */
    static void ensureExists(CrudRepository<?> repository, Long id, String label) {
        if (!repository.existsById(id)) {
            throw new NotFoundException(label + " " + id + " not found");
        }
    }

    /** An id sent inside the request body must point to an existing record, otherwise the answer is 400. */
    static void ensureReferenced(CrudRepository<?> repository, Long id, String field) {
        if (!repository.existsById(id)) {
            throw new ValidationException(field + " " + id + " does not exist");
        }
    }
}
