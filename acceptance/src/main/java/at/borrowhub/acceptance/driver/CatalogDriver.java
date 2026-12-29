package at.borrowhub.acceptance.driver;

import java.util.List;
import java.util.Map;

public interface CatalogDriver {

    String addEquipment(String name, String description, String category, Map<String, String> specs);

    void assertEquipmentVisible(String equipmentName);

    String addUnit(String equipmentName, String condition);

    void assertUnitListed(String equipmentName, String unitCode, String condition);

    void assertDuplicateUnitCodeRejected(String equipmentName, String unitCode);

    void assertSearchMatches(String query, String category, Map<String, String> specs,
                             List<String> expectedNames, List<String> excludedNames);
}
