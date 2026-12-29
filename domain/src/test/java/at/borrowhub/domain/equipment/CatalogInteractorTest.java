package at.borrowhub.domain.equipment;

import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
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
        EquipmentDetails details = equipmentDetails("Camera", Category.CAMERA);

        Equipment camera = catalogInteractor.addEquipment(details);

        assertThat(camera.details()).isEqualTo(details);
        assertThat(catalogInteractor.getEquipment(camera.id())).contains(camera);
    }

    @Test
    void returnsEmptyForUnknownEquipment() {
        EquipmentId unknownId = new EquipmentId(UUID.randomUUID());

        assertThat(catalogInteractor.getEquipment(unknownId)).isEmpty();
    }

    @Test
    void findsEquipmentByIdAmongMultiple() {
        EquipmentDetails cameraDetails = equipmentDetails("Camera", Category.CAMERA);
        EquipmentDetails lensDetails = equipmentDetails("Lens", Category.LENS);
        catalogInteractor.addEquipment(cameraDetails);
        Equipment lens = catalogInteractor.addEquipment(lensDetails);

        assertThat(catalogInteractor.getEquipment(lens.id())).contains(lens);
    }

    @Test
    void searchesEquipmentWithFilter() {
        EquipmentDetails cameraDetails = equipmentDetails("Camera", Category.CAMERA);
        EquipmentDetails lensDetails = equipmentDetails("Lens", Category.LENS);
        Equipment camera = catalogInteractor.addEquipment(cameraDetails);
        Equipment lens = catalogInteractor.addEquipment(lensDetails);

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
        EquipmentDetails details = equipmentDetails("Camera", Category.CAMERA);

        Equipment camera = catalogInteractor.addEquipment(details);

        EquipmentUnit unit = catalogInteractor.addUnit(
            camera.id(),
            new UnitCode("CAM-001"),
            Condition.NEW);

        assertThat(catalogInteractor.getUnits(camera.id())).containsExactly(unit);
    }

    @Test
    void rejectsUnitForUnknownEquipment() {
        EquipmentId equipmentId = new EquipmentId(UUID.randomUUID());
        UnitCode unitCode = new UnitCode("CAM-001");

        assertThatThrownBy(() -> catalogInteractor.addUnit(
            equipmentId,
            unitCode,
            Condition.NEW)
        ).isInstanceOf(EquipmentNotFoundException.class);
        assertThat(unitRepository.existsByUnitCode(unitCode)).isFalse();
    }

    @Test
    void rejectsDuplicateUnitCode() {
        EquipmentDetails cameraDetails = equipmentDetails("Camera", Category.CAMERA);
        EquipmentDetails lensDetails = equipmentDetails("Lens", Category.LENS);
        Equipment camera = catalogInteractor.addEquipment(cameraDetails);
        Equipment lens = catalogInteractor.addEquipment(lensDetails);
        UnitCode duplicateCode = new UnitCode("CAM-001");

        catalogInteractor.addUnit(
            camera.id(),
            duplicateCode,
            Condition.NEW);

        EquipmentId lensId = lens.id();
        assertThatThrownBy(() -> catalogInteractor.addUnit(
            lensId,
            duplicateCode,
            Condition.GOOD)
        ).isInstanceOf(UnitCodeAlreadyExistsException.class);
        assertThat(catalogInteractor.getUnits(lensId)).isEmpty();
    }

    @Test
    void listsOnlyUnitsForRequestedEquipment() {
        EquipmentDetails cameraDetails = equipmentDetails("Camera", Category.CAMERA);
        EquipmentDetails lensDetails = equipmentDetails("Lens", Category.LENS);
        Equipment camera = catalogInteractor.addEquipment(cameraDetails);
        Equipment lens = catalogInteractor.addEquipment(lensDetails);

        EquipmentUnit cam1 = catalogInteractor.addUnit(
            camera.id(),
            new UnitCode("CAM-001"),
            Condition.NEW);
        EquipmentUnit cam2 = catalogInteractor.addUnit(
            camera.id(),
            new UnitCode("CAM-002"),
            Condition.GOOD);
        EquipmentUnit lens1 = catalogInteractor.addUnit(
            lens.id(),
            new UnitCode("LENS-001"),
            Condition.FAIR);

        assertThat(catalogInteractor.getUnits(camera.id())).containsExactlyInAnyOrder(cam1, cam2);
        assertThat(catalogInteractor.getUnits(lens.id())).containsExactly(lens1);
    }

    @Test
    void rejectsGettingUnitsForUnknownEquipment() {
        EquipmentId unknownId = new EquipmentId(UUID.randomUUID());

        assertThatThrownBy(() -> catalogInteractor.getUnits(unknownId))
            .isInstanceOf(EquipmentNotFoundException.class);
    }

    private static EquipmentDetails equipmentDetails(final String name, final Category category) {
        return new EquipmentDetails(name,
            "desc",
            category,
            EquipmentTestFixtures.PHOTOS,
            EquipmentTestFixtures.SPECS,
            EquipmentTestFixtures.ACCESSORIES,
            EquipmentTestFixtures.PRICING,
            "notes"
        );
    }
}
