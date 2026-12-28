package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;

import java.util.List;
import java.util.Optional;

public class CatalogInteractor {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository equipmentUnitRepository;

    public CatalogInteractor(final EquipmentRepository equipmentRepository,
                             final EquipmentUnitRepository equipmentUnitRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentUnitRepository = equipmentUnitRepository;
    }

    public void addEquipment(Equipment equipment) {
        equipmentRepository.add(equipment);
    }

    public Optional<Equipment> getEquipment(EquipmentId id) {
        return equipmentRepository.findById(id);
    }

    public void addUnit(final EquipmentUnit unit) {
        if (equipmentUnitRepository.existsByUnitCode(unit.unitCode())) {
            throw new UnitCodeAlreadyExistsException();
        }
        if (!equipmentRepository.existsById(unit.modelId())) {
            throw new EquipmentNotFoundException();
        }
        equipmentUnitRepository.add(unit);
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

    public static class EquipmentNotFoundException extends RuntimeException {
    }

    public static class UnitCodeAlreadyExistsException extends RuntimeException {
    }
}
