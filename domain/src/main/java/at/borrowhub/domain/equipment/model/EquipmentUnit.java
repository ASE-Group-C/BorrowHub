package at.borrowhub.domain.equipment.model;

import java.util.Objects;

public record EquipmentUnit(
    EquipmentUnitId id,
    EquipmentId modelId,
    UnitCode unitCode,
    Condition condition
) {
    public EquipmentUnit {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(modelId, "modelId must not be null");
        Objects.requireNonNull(unitCode, "unitCode must not be null");
        Objects.requireNonNull(condition, "condition must not be null");
    }
}
