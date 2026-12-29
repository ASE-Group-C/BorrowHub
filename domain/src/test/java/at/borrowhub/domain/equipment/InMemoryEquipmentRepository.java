package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final List<Equipment> equipments = new ArrayList<>();

    @Override
    public boolean existsById(EquipmentId id) {
        return equipments.stream().anyMatch(equipment -> equipment.id().equals(id));
    }

    @Override
    public Optional<Equipment> findById(EquipmentId id) {
        return equipments.stream().filter(equipment -> equipment.id().equals(id)).findFirst();
    }

    @Override
    public List<Equipment> findAll(CatalogFilter filter) {
        return equipments.stream()
            .filter(matchesQuery(filter))
            .filter(matchesCategory(filter))
            .filter(matchesSpecifications(filter))
            .toList();
    }

    private static Predicate<Equipment> matchesQuery(final CatalogFilter filter) {
        final String query = filter.query();
        if (query == null || query.isBlank()) {
            return equipment -> true;
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        return equipment -> equipment.name().toLowerCase(Locale.ROOT).contains(normalized)
            || equipment.description().toLowerCase(Locale.ROOT).contains(normalized);
    }

    private static Predicate<Equipment> matchesCategory(final CatalogFilter filter) {
        if (filter.category() == null) {
            return equipment -> true;
        }
        return equipment -> equipment.category().equals(filter.category());
    }

    private static Predicate<Equipment> matchesSpecifications(final CatalogFilter filter) {
        final Map<String, String> specifications = filter.specifications();
        if (specifications == null || specifications.isEmpty()) {
            return equipment -> true;
        }
        return equipment -> specifications.entrySet().stream()
            .allMatch(required -> hasMatchingSpec(equipment.specifications(), required.getKey(), required.getValue()));
    }

    private static boolean hasMatchingSpec(final Map<String, String> equipmentSpecs,
                                           final String key, final String value) {
        return equipmentSpecs.entrySet().stream().anyMatch(entry ->
            entry.getKey().equalsIgnoreCase(key) && entry.getValue().equalsIgnoreCase(value));
    }

    @Override
    public Equipment add(Equipment equipment) {
        equipments.add(equipment);
        return equipment;
    }
}
