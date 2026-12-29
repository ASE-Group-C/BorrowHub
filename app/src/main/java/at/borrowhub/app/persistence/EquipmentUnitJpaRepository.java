package at.borrowhub.app.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface EquipmentUnitJpaRepository extends JpaRepository<EquipmentUnitEntity, UUID> {

    boolean existsByUnitCode(String unitCode);

    List<EquipmentUnitEntity> findByModelId(UUID modelId);
}
