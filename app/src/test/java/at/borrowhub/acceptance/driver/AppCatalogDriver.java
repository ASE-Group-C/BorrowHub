package at.borrowhub.acceptance.driver;

import at.borrowhub.app.api.EquipmentController.CreateEquipmentRequest;
import at.borrowhub.app.api.EquipmentController.CreateEquipmentUnitRequest;
import at.borrowhub.app.api.EquipmentController.EquipmentResponse;
import at.borrowhub.app.api.EquipmentController.EquipmentUnitResponse;
import at.borrowhub.app.api.EquipmentController.PricingDto;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static at.borrowhub.app.api.EquipmentController.BASE_PATH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

public class AppCatalogDriver implements CatalogDriver {

    private static final PricingDto DEFAULT_PRICING = new PricingDto(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );

    private final Map<String, UUID> equipmentIds = new HashMap<>();

    private final MockMvcTester mockMvc;
    private final JsonMapper jsonMapper;

    public AppCatalogDriver(MockMvcTester mockMvc, JsonMapper jsonMapper) {
        this.mockMvc = mockMvc;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public String addEquipment(String name, String description, String category, Map<String, String> specs) {
        String uniqueName = name + "-" + UUID.randomUUID();
        CreateEquipmentRequest request = new CreateEquipmentRequest(
            uniqueName,
            description,
            Category.valueOf(category),
            specs,
            List.of("battery"),
            DEFAULT_PRICING,
            ""
        );
        MvcTestResult result = post(BASE_PATH, request);
        EquipmentResponse created = assertThat(result)
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .convertTo(EquipmentResponse.class)
            .actual();
        equipmentIds.put(created.name(), created.id());
        return created.name();
    }

    @Override
    public void assertEquipmentVisible(String equipmentName) {
        UUID equipmentId = equipmentIds.get(equipmentName);
        MvcTestResult mvcTestResult = mockMvc.get().uri(BASE_PATH + "/" + equipmentId)
            .with(user("alice")).with(csrf())
            .exchange();
        assertThat(mvcTestResult).hasStatus(HttpStatus.OK);
    }

    @Override
    public String addUnit(String equipmentName, String condition) {
        UUID equipmentId = equipmentIds.get(equipmentName);
        CreateEquipmentUnitRequest request = new CreateEquipmentUnitRequest(
            "unit-" + UUID.randomUUID(),
            Condition.valueOf(condition)
        );
        MvcTestResult mvcTestResult = post(BASE_PATH + "/" + equipmentId + "/units", request);
        EquipmentUnitResponse response = assertThat(mvcTestResult)
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .convertTo(EquipmentUnitResponse.class)
            .actual();
        return response.unitCode();
    }

    @Override
    public void assertUnitListed(String equipmentName, String unitCode, String condition) {
        UUID equipmentId = equipmentIds.get(equipmentName);
        List<? extends EquipmentUnitResponse> units =
            mockMvc.get().uri(BASE_PATH + "/" + equipmentId + "/units").with(user("alice")).with(csrf())
                .exchange()
                .assertThat()
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .convertTo(InstanceOfAssertFactories.list(EquipmentUnitResponse.class))
                .actual();
        assertThat(units).anyMatch(unit ->
            unit.unitCode().equals(unitCode) && unit.condition().name().equals(condition)
        );
    }

    @Override
    public void assertDuplicateUnitCodeRejected(String equipmentName, String unitCode) {
        UUID equipmentId = equipmentIds.get(equipmentName);
        post(BASE_PATH + "/" + equipmentId + "/units", new CreateEquipmentUnitRequest(unitCode, Condition.NEW))
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT);
    }

    @Override
    public void assertSearchMatches(String query, String category, Map<String, String> specs,
                                    List<String> expectedNames, List<String> excludedNames) {
        MockMvcTester.MockMvcRequestBuilder requestBuilder = mockMvc.get().uri(BASE_PATH).with(user("alice"));
        if (query != null) {
            requestBuilder.param("query", query);
        }
        if (category != null) {
            requestBuilder.param("category", category);
        }
        if (specs != null) {
            specs.forEach((key, value) -> requestBuilder.param("spec", key + ":" + value));
        }

        List<? extends EquipmentResponse> results = requestBuilder.exchange()
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .convertTo(InstanceOfAssertFactories.list(EquipmentResponse.class))
            .actual();

        List<String> names = results.stream().map(EquipmentResponse::name).toList();
        assertThat(names).containsAll(expectedNames);
        if (!excludedNames.isEmpty()) {
            assertThat(names).doesNotContainAnyElementsOf(excludedNames);
        }
    }

    private MvcTestResult post(String uri, Object body) {
        return mockMvc.post().uri(uri).with(user("alice")).with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(body))
            .exchange();
    }
}
