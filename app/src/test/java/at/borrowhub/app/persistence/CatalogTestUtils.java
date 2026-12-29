package at.borrowhub.app.persistence;

import org.springframework.stereotype.Component;

@Component
public class CatalogTestUtils {

    private final EquipmentJpaRepository equipmentJpaRepository;
    private final EquipmentUnitJpaRepository equipmentUnitJpaRepository;

    CatalogTestUtils(EquipmentJpaRepository equipmentJpaRepository,
                     EquipmentUnitJpaRepository equipmentUnitJpaRepository) {
        this.equipmentJpaRepository = equipmentJpaRepository;
        this.equipmentUnitJpaRepository = equipmentUnitJpaRepository;
    }

    public void deleteAllEquipment() {
        equipmentUnitJpaRepository.deleteAll();
        equipmentJpaRepository.deleteAll();
    }
}
