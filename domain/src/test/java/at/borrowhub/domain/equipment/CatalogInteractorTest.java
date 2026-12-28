package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.CatalogInteractor.EquipmentNotFoundException;
import at.borrowhub.domain.equipment.CatalogInteractor.UnitCodeAlreadyExistsException;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.EquipmentUnitId;
import at.borrowhub.domain.equipment.model.UnitCode;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogInteractorTest {

    private final InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
    private final InMemoryEquipmentUnitRepository unitRepository = new InMemoryEquipmentUnitRepository();
    private final CatalogInteractor catalogInteractor = new CatalogInteractor(equipmentRepository, unitRepository);

    @Test
    void addsNewEquipment() {
        Equipment camera = equipment("Camera", Category.CAMERA);

        catalogInteractor.addEquipment(camera);

        assertThat(catalogInteractor.getEquipment(camera.id())).contains(camera);
    }

    @Test
    void returnsEmptyForUnknownEquipment() {
        EquipmentId unknownId = new EquipmentId(UUID.randomUUID());

        assertThat(catalogInteractor.getEquipment(unknownId)).isEmpty();
    }

    @Test
    void findsEquipmentByIdAmongMultiple() {
        Equipment camera = equipment("Camera", Category.CAMERA);
        Equipment lens = equipment("Lens", Category.LENS);
        catalogInteractor.addEquipment(camera);
        catalogInteractor.addEquipment(lens);

        assertThat(catalogInteractor.getEquipment(lens.id())).contains(lens);
    }

    @Test
    void searchesEquipmentWithFilter() {
        Equipment camera = equipment("Camera", Category.CAMERA);
        Equipment lens = equipment("Lens", Category.LENS);
        catalogInteractor.addEquipment(camera);
        catalogInteractor.addEquipment(lens);

        assertThat(catalogInteractor.searchEquipment(emptyFilter()))
            .containsExactlyInAnyOrder(camera, lens);
        assertThat(catalogInteractor.searchEquipment(new CatalogFilter(null, Category.LENS, Map.of())))
            .containsExactly(lens);
    }

    private CatalogFilter emptyFilter() {
        return new CatalogFilter(null, null, Map.of());
    }

    @Test
    void addsUnitForExistingEquipment() {
        Equipment camera = equipment("Camera", Category.CAMERA);
        catalogInteractor.addEquipment(camera);
        EquipmentUnit unit = unit(camera.id(), "CAM-001", Condition.NEW);

        catalogInteractor.addUnit(unit);

        assertThat(catalogInteractor.getUnits(camera.id())).containsExactly(unit);
    }

    @Test
    void rejectsUnitForUnknownEquipment() {
        EquipmentUnit unit = unit(new EquipmentId(UUID.randomUUID()), "CAM-001", Condition.NEW);

        assertThatThrownBy(() -> catalogInteractor.addUnit(unit))
            .isInstanceOf(EquipmentNotFoundException.class);
        assertThat(unitRepository.existsByUnitCode(unit.unitCode())).isFalse();
    }

    @Test
    void rejectsDuplicateUnitCode() {
        Equipment camera = equipment("Camera", Category.CAMERA);
        Equipment lens = equipment("Lens", Category.LENS);
        catalogInteractor.addEquipment(camera);
        catalogInteractor.addEquipment(lens);

        EquipmentUnit first = unit(camera.id(), "CAM-001", Condition.NEW);
        EquipmentUnit duplicate = unit(lens.id(), "CAM-001", Condition.GOOD);
        catalogInteractor.addUnit(first);

        assertThatThrownBy(() -> catalogInteractor.addUnit(duplicate))
            .isInstanceOf(UnitCodeAlreadyExistsException.class);
        assertThat(catalogInteractor.getUnits(lens.id())).isEmpty();
    }

    @Test
    void listsOnlyUnitsForRequestedEquipment() {
        Equipment camera = equipment("Camera", Category.CAMERA);
        Equipment lens = equipment("Lens", Category.LENS);
        catalogInteractor.addEquipment(camera);
        catalogInteractor.addEquipment(lens);

        EquipmentUnit cam1 = unit(camera.id(), "CAM-001", Condition.NEW);
        EquipmentUnit cam2 = unit(camera.id(), "CAM-002", Condition.GOOD);
        EquipmentUnit lens1 = unit(lens.id(), "LENS-001", Condition.FAIR);
        catalogInteractor.addUnit(cam1);
        catalogInteractor.addUnit(cam2);
        catalogInteractor.addUnit(lens1);

        assertThat(catalogInteractor.getUnits(camera.id())).containsExactlyInAnyOrder(cam1, cam2);
        assertThat(catalogInteractor.getUnits(lens.id())).containsExactly(lens1);
    }

    @Test
    void rejectsGettingUnitsForUnknownEquipment() {
        EquipmentId unknownId = new EquipmentId(UUID.randomUUID());

        assertThatThrownBy(() -> catalogInteractor.getUnits(unknownId))
            .isInstanceOf(EquipmentNotFoundException.class);
    }

    private static Equipment equipment(final String name, final Category category) {
        return new Equipment(
            new EquipmentId(UUID.randomUUID()),
            name,
            "desc",
            category,
            EquipmentTestFixtures.PHOTOS,
            EquipmentTestFixtures.SPECS,
            EquipmentTestFixtures.ACCESSORIES,
            EquipmentTestFixtures.PRICING,
            "notes"
        );
    }

    private static EquipmentUnit unit(final EquipmentId modelId, final String code, final Condition condition) {
        return new EquipmentUnit(new EquipmentUnitId(UUID.randomUUID()), modelId, new UnitCode(code), condition);
    }
}
