package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.CatalogDriver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

abstract class CatalogScenario {

    private static final String CAMERA_CATEGORY = "CAMERA";
    private static final String LENS_CATEGORY = "LENS";
    private static final String CONDITION_NEW = "NEW";
    private static final String CONDITION_GOOD = "GOOD";
    private static final String MOUNT_SPEC = "mount";
    private static final String DEFAULT_NAME = "Camera";
    private static final String DEFAULT_DESC = "desc";

    final CatalogDriver catalogDriver;

    CatalogScenario(final CatalogDriver catalogDriverToUse) {
        this.catalogDriver = catalogDriverToUse;
    }

    @Test
    void addEquipmentToCatalog() {
        String camera = catalogDriver.addEquipment(
            DEFAULT_NAME, DEFAULT_DESC, CAMERA_CATEGORY, Map.of(MOUNT_SPEC, "E"));

        catalogDriver.assertEquipmentVisible(camera);
    }

    @Test
    void trackPhysicalUnitsSeparately() {
        String camera = catalogDriver.addEquipment(DEFAULT_NAME, DEFAULT_DESC, CAMERA_CATEGORY, Map.of());
        String firstUnit = catalogDriver.addUnit(camera, CONDITION_NEW);
        String secondUnit = catalogDriver.addUnit(camera, CONDITION_GOOD);

        catalogDriver.assertUnitListed(camera, firstUnit, CONDITION_NEW);
        catalogDriver.assertUnitListed(camera, secondUnit, CONDITION_GOOD);
    }

    @Test
    void rejectDuplicateUnitCode() {
        String camera = catalogDriver.addEquipment(DEFAULT_NAME, DEFAULT_DESC, CAMERA_CATEGORY, Map.of());
        String unitCode = catalogDriver.addUnit(camera, CONDITION_NEW);

        catalogDriver.assertDuplicateUnitCodeRejected(camera, unitCode);
    }

    @Test
    void searchAndFilterCatalog() {
        String camera = catalogDriver.addEquipment(
            "Cam A", "video body", CAMERA_CATEGORY, Map.of(MOUNT_SPEC, "E", "res", "4K"));
        String lens = catalogDriver.addEquipment(
            "Lens B", "wide lens", LENS_CATEGORY, Map.of(MOUNT_SPEC, "RF"));

        catalogDriver.assertSearchMatches("video", null, Map.of(), List.of(camera), List.of(lens));
        catalogDriver.assertSearchMatches(null, LENS_CATEGORY, Map.of(), List.of(lens), List.of(camera));
        catalogDriver.assertSearchMatches(
            null, null, Map.of(MOUNT_SPEC, "e", "res", "4k"), List.of(camera), List.of(lens));
    }
}
