package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.EquipmentUnitId;
import at.borrowhub.domain.equipment.model.UnitCode;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CatalogInteractor {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository equipmentUnitRepository;

    public CatalogInteractor(final EquipmentRepository equipmentRepository,
                             final EquipmentUnitRepository equipmentUnitRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentUnitRepository = equipmentUnitRepository;
    }

    public Equipment addEquipment(EquipmentDetails equipmentDetails) {
        EquipmentId id = new EquipmentId(UUID.randomUUID());
        Equipment equipment = new Equipment(id, equipmentDetails);
        return equipmentRepository.add(equipment);
    }

    public Optional<Equipment> getEquipment(EquipmentId id) {
        return equipmentRepository.findById(id);
    }

    public EquipmentUnit addUnit(final EquipmentId modelId, final UnitCode unitCode, final Condition condition) {
        if (equipmentUnitRepository.existsByUnitCode(unitCode)) {
            throw new UnitCodeAlreadyExistsException();
        }
        if (!equipmentRepository.existsById(modelId)) {
            throw new EquipmentNotFoundException();
        }
        EquipmentUnit unit = new EquipmentUnit(new EquipmentUnitId(UUID.randomUUID()), modelId, unitCode, condition);
        return equipmentUnitRepository.add(unit);
    }

    public List<EquipmentUnit> getUnits(final EquipmentId id) {
        if (!equipmentRepository.existsById(id)) {
            throw new EquipmentNotFoundException();
        }
        return equipmentUnitRepository.findByModelId(id);
    }

    public List<Equipment> searchEquipment(final CatalogFilter filter) {
        return equipmentRepository.findAll(filter);
    }
}
