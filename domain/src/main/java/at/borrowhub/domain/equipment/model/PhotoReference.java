package at.borrowhub.domain.equipment.model;

import static at.borrowhub.domain.equipment.model.Preconditions.requireNonBlank;

public record PhotoReference(String value) {

    public PhotoReference {
        requireNonBlank(value, "value");
    }
}
