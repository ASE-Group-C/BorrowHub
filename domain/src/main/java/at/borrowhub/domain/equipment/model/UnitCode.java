package at.borrowhub.domain.equipment.model;

import static at.borrowhub.domain.equipment.model.Preconditions.requireNonBlank;

public record UnitCode(String value) {

    public UnitCode {
        requireNonBlank(value, "value");
    }
}
