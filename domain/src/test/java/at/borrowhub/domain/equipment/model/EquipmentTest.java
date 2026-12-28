package at.borrowhub.domain.equipment.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EquipmentTest {

    private static final EquipmentId ID = new EquipmentId(UUID.randomUUID());
    private static final List<PhotoReference> PHOTOS = List.of(new PhotoReference("photo1.jpg"));
    private static final Map<String, String> SPECS = Map.of("res", "4k");
    private static final List<String> ACCESSORIES = List.of("battery");
    private static final Pricing PRICING = new Pricing(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new Equipment(
            ID, "   ", "desc", Category.CAMERA, PHOTOS, SPECS, ACCESSORIES, PRICING, "notes"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allowsEmptyCollectionsAndInstructions() {
        Equipment equipment = new Equipment(
            ID, "Camera", "desc", Category.CAMERA, List.of(), Map.of(), List.of(), PRICING, "");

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
            ID, "Camera", "desc", Category.CAMERA, photos, specs, accessories, PRICING, "");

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
