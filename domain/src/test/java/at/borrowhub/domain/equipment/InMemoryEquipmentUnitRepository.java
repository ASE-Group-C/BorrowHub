package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.UnitCode;

import java.util.ArrayList;
import java.util.List;

public class InMemoryEquipmentUnitRepository implements EquipmentUnitRepository {

    private final List<EquipmentUnit> units = new ArrayList<>();

    @Override
    public boolean existsByUnitCode(UnitCode unitCode) {
        return units.stream().anyMatch(unit -> unit.unitCode().equals(unitCode));
    }

    @Override
    public List<EquipmentUnit> findByModelId(EquipmentId modelId) {
        return units.stream()
            .filter(unit -> unit.modelId().equals(modelId))
            .toList();
    }

    @Override
    public EquipmentUnit add(EquipmentUnit unit) {
        units.add(unit);
        return unit;
    }
}
