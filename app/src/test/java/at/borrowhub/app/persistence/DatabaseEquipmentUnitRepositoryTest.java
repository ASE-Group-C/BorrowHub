package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.UnitCodeAlreadyExistsException;
import at.borrowhub.domain.equipment.EquipmentUnitRepository;
import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.EquipmentUnitId;
import at.borrowhub.domain.equipment.model.UnitCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DatabaseEquipmentUnitRepositoryTest {

    @Autowired
    private EquipmentUnitRepository unitRepository;

    @Autowired
    private EquipmentUnitJpaRepository jpaRepository;

    @BeforeEach
    void deleteUnits() {
        jpaRepository.deleteAll();
    }

    @Test
    void storesAndFindsUnitsByModelId() {
        EquipmentId cameraId = new EquipmentId(UUID.randomUUID());
        EquipmentId lensId = new EquipmentId(UUID.randomUUID());
        EquipmentUnit cam1 = unit(cameraId, "CAM-001", Condition.NEW);
        EquipmentUnit cam2 = unit(cameraId, "CAM-002", Condition.GOOD);
        EquipmentUnit lens1 = unit(lensId, "LENS-001", Condition.FAIR);

        unitRepository.add(cam1);
        unitRepository.add(cam2);
        unitRepository.add(lens1);

        assertThat(unitRepository.findByModelId(cameraId)).containsExactlyInAnyOrder(cam1, cam2);
        assertThat(unitRepository.existsByUnitCode(new UnitCode("CAM-001"))).isTrue();
        assertThat(unitRepository.existsByUnitCode(new UnitCode("UNKNOWN"))).isFalse();
    }

    @Test
    void returnsEmptyListForUnknownModel() {
        assertThat(unitRepository.findByModelId(new EquipmentId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    void reportsDuplicateUnitCode() {
        EquipmentUnit first = unit(new EquipmentId(UUID.randomUUID()), "CAM-001", Condition.NEW);
        EquipmentUnit duplicate = unit(new EquipmentId(UUID.randomUUID()), "CAM-001", Condition.GOOD);
        unitRepository.add(first);

        assertThatThrownBy(() -> unitRepository.add(duplicate))
            .isInstanceOf(UnitCodeAlreadyExistsException.class);
    }

    private static EquipmentUnit unit(final EquipmentId modelId, final String code, final Condition condition) {
        return new EquipmentUnit(new EquipmentUnitId(UUID.randomUUID()), modelId, new UnitCode(code), condition);
    }
}
