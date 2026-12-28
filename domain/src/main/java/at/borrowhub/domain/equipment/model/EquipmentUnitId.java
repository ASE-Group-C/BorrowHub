package at.borrowhub.domain.equipment.model;

import java.util.Objects;
import java.util.UUID;

public record EquipmentUnitId(UUID id) {
    public EquipmentUnitId {
        Objects.requireNonNull(id, "id must not be null");
    }
}
