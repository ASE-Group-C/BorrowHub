package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.EquipmentUnitRepository;
import at.borrowhub.domain.equipment.UnitCodeAlreadyExistsException;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.UnitCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class DatabaseEquipmentUnitRepository implements EquipmentUnitRepository {

    private final EquipmentUnitJpaRepository equipmentUnitJpaRepository;

    DatabaseEquipmentUnitRepository(EquipmentUnitJpaRepository equipmentUnitJpaRepository) {
        this.equipmentUnitJpaRepository = equipmentUnitJpaRepository;
    }

    @Override
    public boolean existsByUnitCode(UnitCode unitCode) {
        return equipmentUnitJpaRepository.existsByUnitCode(unitCode.value());
    }

    @Override
    public List<EquipmentUnit> findByModelId(EquipmentId modelId) {
        return equipmentUnitJpaRepository.findByModelId(modelId.id()).stream()
            .map(EquipmentUnitEntity::toEquipmentUnit)
            .toList();
    }

    @Override
    public EquipmentUnit add(EquipmentUnit unit) {
        try {
            EquipmentUnitEntity saved = equipmentUnitJpaRepository.saveAndFlush(EquipmentUnitEntity.from(unit));
            return EquipmentUnitEntity.toEquipmentUnit(saved);
        } catch (DataIntegrityViolationException e) {
            if (existsByUnitCode(unit.unitCode())) {
                throw new UnitCodeAlreadyExistsException();
            }
            throw e;
        }
    }
}
