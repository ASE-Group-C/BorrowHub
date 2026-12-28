package at.borrowhub.domain.equipment.model;

import java.util.Objects;
import java.util.UUID;

public record EquipmentId(UUID id) {
    public EquipmentId {
        Objects.requireNonNull(id, "id must not be null");
    }
}
