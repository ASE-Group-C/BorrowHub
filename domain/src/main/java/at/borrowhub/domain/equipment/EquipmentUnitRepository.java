package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.UnitCode;

import java.util.List;

public interface EquipmentUnitRepository {

    boolean existsByUnitCode(UnitCode unitCode);

    List<EquipmentUnit> findByModelId(EquipmentId modelId);

    EquipmentUnit add(EquipmentUnit unit);
}
