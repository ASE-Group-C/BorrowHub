package at.borrowhub.domain.equipment.model;

import java.util.Objects;

final class Preconditions {

    private Preconditions() {
    }

    static void requireNonBlank(final String value, final String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }
}
