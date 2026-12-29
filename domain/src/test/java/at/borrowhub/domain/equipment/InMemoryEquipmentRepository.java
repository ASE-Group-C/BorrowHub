package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;

import java.util.ArrayList;
import java.util.List;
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

    private Predicate<Equipment> matchesQuery(final CatalogFilter filter) {
        final String query = filter.query();
        if (query == null || query.isBlank()) {
            return equipment -> true;
        }
        return equipment -> equipment.name().contains(query);
    }

    private Predicate<Equipment> matchesCategory(final CatalogFilter filter) {
        if (filter.category() == null) {
            return equipment -> true;
        }
        return equipment -> equipment.category().equals(filter.category());
    }

    private Predicate<Equipment> matchesSpecifications(final CatalogFilter filter) {
        final var specifications = filter.specifications();
        if (specifications == null || specifications.isEmpty()) {
            return equipment -> true;
        }
        return equipment -> equipment.specifications().entrySet().containsAll(specifications.entrySet());
    }

    @Override
    public Equipment add(Equipment equipment) {
        equipments.add(equipment);
        return equipment;
    }
}
