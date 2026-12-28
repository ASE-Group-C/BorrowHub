package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EquipmentUnitTest {

    private static final EquipmentUnitId UNIT_ID = new EquipmentUnitId(UUID.randomUUID());
    private static final EquipmentId MODEL_ID = new EquipmentId(UUID.randomUUID());
    private static final UnitCode CODE = new UnitCode("CAM-001");

    @Test
    void createsEquipmentUnit() {
        EquipmentUnit unit = new EquipmentUnit(UNIT_ID, MODEL_ID, CODE, Condition.NEW);

        assertThat(unit.id()).isEqualTo(UNIT_ID);
        assertThat(unit.modelId()).isEqualTo(MODEL_ID);
        assertThat(unit.unitCode()).isEqualTo(CODE);
        assertThat(unit.condition()).isEqualTo(Condition.NEW);
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThatThrownBy(() -> new EquipmentUnit(null, MODEL_ID, CODE, Condition.NEW))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new EquipmentUnit(UNIT_ID, null, CODE, Condition.NEW))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new EquipmentUnit(UNIT_ID, MODEL_ID, null, Condition.NEW))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new EquipmentUnit(UNIT_ID, MODEL_ID, CODE, null))
            .isInstanceOf(NullPointerException.class);
    }
}
