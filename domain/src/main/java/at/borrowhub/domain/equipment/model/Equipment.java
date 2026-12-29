package at.borrowhub.domain.equipment.model;

import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

public record Equipment(
    EquipmentId id,
    EquipmentDetails details
) {
    public Equipment {
        requireNonNull(id, "id must not be null");
        requireNonNull(details, "details must not be null");
    }

    public String name() {
        return details.name();
    }

    public List<String> includedAccessories() {
        return details.includedAccessories();
    }

    public Category category() {
        return details.category();
    }

    public String description() {
        return details.description();
    }

    public Pricing pricing() {
        return details.pricing();
    }

    public Map<String, String> specifications() {
        return details.specifications();
    }

    public String lendingInstructions() {
        return details.lendingInstructions();
    }

    public List<PhotoReference> photos() {
        return details.photos();
    }
}
