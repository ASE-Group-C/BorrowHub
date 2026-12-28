package at.borrowhub.domain.equipment.model;

import java.util.List;
import java.util.Map;

import static at.borrowhub.domain.equipment.model.Preconditions.requireNonBlank;
import static java.util.Objects.requireNonNull;

public record Equipment(
    EquipmentId id,
    String name,
    String description,
    Category category,
    List<PhotoReference> photos,
    Map<String, String> specifications,
    List<String> includedAccessories,
    Pricing pricing,
    String lendingInstructions
) {

    public Equipment {
        requireNonNull(id, "id must not be null");
        requireNonBlank(name, "name");
        requireNonNull(description, "description must not be null");
        requireNonNull(category, "category must not be null");
        requireNonNull(pricing, "pricing must not be null");
        requireNonNull(lendingInstructions, "lendingInstructions must not be null");
        photos = List.copyOf(photos);
        specifications = Map.copyOf(specifications);
        includedAccessories = List.copyOf(includedAccessories);
    }
}
