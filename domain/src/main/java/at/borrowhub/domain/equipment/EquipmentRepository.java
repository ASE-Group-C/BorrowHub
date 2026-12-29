package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {

    boolean existsById(EquipmentId id);

    Optional<Equipment> findById(EquipmentId id);

    List<Equipment> findAll(CatalogFilter filter);

    Equipment add(Equipment equipment);
}
