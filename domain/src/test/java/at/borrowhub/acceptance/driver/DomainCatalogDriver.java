package at.borrowhub.acceptance.driver;

import at.borrowhub.domain.equipment.CatalogFilter;
import at.borrowhub.domain.equipment.CatalogInteractor;
import at.borrowhub.domain.equipment.EquipmentRepository;
import at.borrowhub.domain.equipment.EquipmentUnitRepository;
import at.borrowhub.domain.equipment.InMemoryEquipmentRepository;
import at.borrowhub.domain.equipment.InMemoryEquipmentUnitRepository;
import at.borrowhub.domain.equipment.UnitCodeAlreadyExistsException;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.Pricing;
import at.borrowhub.domain.equipment.model.UnitCode;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DomainCatalogDriver implements CatalogDriver {

    private static final Pricing DEFAULT_PRICING = new Pricing(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );

    private final EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
    private final EquipmentUnitRepository unitRepository = new InMemoryEquipmentUnitRepository();
    private final CatalogInteractor catalogInteractor = new CatalogInteractor(equipmentRepository, unitRepository);
    private final Map<String, EquipmentId> equipmentIds = new HashMap<>();

    private int addedUnits;

    @Override
    public String addEquipment(final String name, final String description, final String category,
                               final Map<String, String> specs) {
        EquipmentDetails details = new EquipmentDetails(
            name,
            description,
            Category.valueOf(category),
            List.of(),
            specs,
            List.of("battery"),
            DEFAULT_PRICING,
            ""
        );
        Equipment equipment = catalogInteractor.addEquipment(details);
        equipmentIds.put(equipment.name(), equipment.id());
        return equipment.name();
    }

    @Override
    public void assertEquipmentVisible(final String equipmentName) {
        EquipmentId id = equipmentIds.get(equipmentName);
        assertThat(catalogInteractor.getEquipment(id))
            .isPresent()
            .get()
            .extracting(Equipment::name)
            .isEqualTo(equipmentName);
    }

    @Override
    public String addUnit(final String equipmentName, final String condition) {
        addedUnits++;
        EquipmentId id = equipmentIds.get(equipmentName);
        EquipmentUnit unit = catalogInteractor.addUnit(
            id,
            new UnitCode("UNIT-" + addedUnits),
            Condition.valueOf(condition)
        );
        return unit.unitCode().value();
    }

    @Override
    public void assertUnitListed(final String equipmentName, final String unitCode, final String condition) {
        EquipmentId id = equipmentIds.get(equipmentName);
        List<EquipmentUnit> units = catalogInteractor.getUnits(id);
        assertThat(units).anyMatch(unit ->
            unit.unitCode().value().equals(unitCode) && unit.condition().name().equals(condition));
    }

    @Override
    public void assertDuplicateUnitCodeRejected(final String equipmentName, final String unitCode) {
        EquipmentId id = equipmentIds.get(equipmentName);
        UnitCode duplicate = new UnitCode(unitCode);

        assertThatThrownBy(() -> catalogInteractor.addUnit(id, duplicate, Condition.NEW))
            .isInstanceOf(UnitCodeAlreadyExistsException.class);
    }

    @Override
    public void assertSearchMatches(final String query, final String category, final Map<String, String> specs,
                                    final List<String> expectedNames, final List<String> excludedNames) {
        Category filterCategory = category == null ? null : Category.valueOf(category);
        CatalogFilter filter = new CatalogFilter(query, filterCategory, specs);

        List<String> names = catalogInteractor.searchEquipment(filter).stream()
            .map(Equipment::name)
            .toList();

        assertThat(names).containsAll(expectedNames);
        if (!excludedNames.isEmpty()) {
            assertThat(names).doesNotContainAnyElementsOf(excludedNames);
        }
    }
}
