package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Category;

import java.util.Map;

public record CatalogFilter(
    String query,
    Category category,
    Map<String, String> specifications
) {
}
