package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.PhotoReference;
import at.borrowhub.domain.equipment.model.Pricing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class EquipmentTestFixtures {

    private EquipmentTestFixtures() {
    }

    public static final EquipmentId ID = new EquipmentId(UUID.randomUUID());
    public static final String NAME = "Camera";
    public static final List<PhotoReference> PHOTOS = List.of(new PhotoReference("photo1.jpg"));
    public static final Map<String, String> SPECS = Map.of("res", "4k");
    public static final List<String> ACCESSORIES = List.of("battery");
    public static final Pricing PRICING = new Pricing(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );
}
