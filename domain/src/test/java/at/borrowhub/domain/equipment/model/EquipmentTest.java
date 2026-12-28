package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static at.borrowhub.domain.equipment.EquipmentTestFixtures.ACCESSORIES;
import static at.borrowhub.domain.equipment.EquipmentTestFixtures.ID;
import static at.borrowhub.domain.equipment.EquipmentTestFixtures.NAME;
import static at.borrowhub.domain.equipment.EquipmentTestFixtures.PHOTOS;
import static at.borrowhub.domain.equipment.EquipmentTestFixtures.PRICING;
import static at.borrowhub.domain.equipment.EquipmentTestFixtures.SPECS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EquipmentTest {

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new Equipment(
            ID, "   ", "desc", Category.CAMERA, PHOTOS, SPECS, ACCESSORIES, PRICING, "notes"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allowsEmptyCollectionsAndInstructions() {
        Equipment equipment = new Equipment(
            ID, NAME, "desc", Category.CAMERA, List.of(), Map.of(), List.of(), PRICING, "");

        assertThat(equipment.photos()).isEmpty();
        assertThat(equipment.specifications()).isEmpty();
        assertThat(equipment.includedAccessories()).isEmpty();
        assertThat(equipment.lendingInstructions()).isEmpty();
    }

    @Test
    void copiesCollectionsDefensively() {
        List<PhotoReference> photos = new ArrayList<>(PHOTOS);
        Map<String, String> specs = new HashMap<>(SPECS);
        List<String> accessories = new ArrayList<>(ACCESSORIES);

        Equipment equipment = new Equipment(
            ID, NAME, "desc", Category.CAMERA, photos, specs, accessories, PRICING, "");

        photos.add(new PhotoReference("photo2.jpg"));
        specs.put("fps", "60");
        accessories.add("strap");

        assertThat(equipment.photos()).containsExactly(new PhotoReference("photo1.jpg"));
        assertThat(equipment.specifications()).containsExactly(Map.entry("res", "4k"));
        assertThat(equipment.includedAccessories()).containsExactly("battery");

        List<PhotoReference> storedPhotos = equipment.photos();
        Map<String, String> storedSpecs = equipment.specifications();
        List<String> storedAccessories = equipment.includedAccessories();

        PhotoReference newPhoto = new PhotoReference("photo3.jpg");
        assertThatThrownBy(() -> storedPhotos.add(newPhoto)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> storedSpecs.put("a", "b")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> storedAccessories.add("cap")).isInstanceOf(UnsupportedOperationException.class);
    }
}
