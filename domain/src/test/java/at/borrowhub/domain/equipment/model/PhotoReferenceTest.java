package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhotoReferenceTest {

    @Test
    void createsPhotoReference() {
        assertThat(new PhotoReference("photo1.jpg").value()).isEqualTo("photo1.jpg");
    }

    @Test
    void rejectsNullOrBlankValue() {
        assertThatThrownBy(() -> new PhotoReference(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new PhotoReference("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PhotoReference("   ")).isInstanceOf(IllegalArgumentException.class);
    }
}
