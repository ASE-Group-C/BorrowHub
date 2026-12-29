package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.EquipmentUnitId;
import at.borrowhub.domain.equipment.model.UnitCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "equipment_unit")
class EquipmentUnitEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID modelId;

    @Column(nullable = false, unique = true)
    private String unitCode;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Condition condition;

    protected EquipmentUnitEntity() {
    }

    public static EquipmentUnitEntity from(final EquipmentUnit equipmentUnit) {
        EquipmentUnitEntity entity = new EquipmentUnitEntity();
        entity.id = equipmentUnit.id().id();
        entity.modelId = equipmentUnit.modelId().id();
        entity.unitCode = equipmentUnit.unitCode().value();
        entity.condition = equipmentUnit.condition();
        return entity;
    }

    public static EquipmentUnit toEquipmentUnit(final EquipmentUnitEntity entity) {
        return new EquipmentUnit(
            new EquipmentUnitId(entity.id),
            new EquipmentId(entity.modelId),
            new UnitCode(entity.unitCode),
            entity.condition
        );
    }
}
