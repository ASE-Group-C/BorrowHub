package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnitCodeTest {

    @Test
    void createsUnitCode() {
        assertThat(new UnitCode("CAM-001").value()).isEqualTo("CAM-001");
    }

    @Test
    void rejectsNullOrBlankCode() {
        assertThatThrownBy(() -> new UnitCode(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new UnitCode("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new UnitCode("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}
