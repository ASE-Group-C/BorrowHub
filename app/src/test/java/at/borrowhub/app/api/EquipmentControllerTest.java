package at.borrowhub.app.api;

import at.borrowhub.app.api.EquipmentController.EquipmentResponse;
import at.borrowhub.app.api.EquipmentController.EquipmentUnitResponse;
import at.borrowhub.app.api.EquipmentController.PricingDto;
import at.borrowhub.app.persistence.CatalogTestUtils;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static at.borrowhub.app.api.EquipmentController.BASE_PATH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.InstanceOfAssertFactories.list;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
class EquipmentControllerTest {

    private static final PricingDto PRICING = new PricingDto(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private CatalogTestUtils catalogTestUtils;

    @BeforeEach
    void cleanDatabase() {
        catalogTestUtils.deleteAllEquipment();
    }

    @Test
    void createsAndFetchesEquipment() {
        MvcTestResult created = createEquipment("Camera", "desc", "CAMERA", "{\"res\": \"4k\"}");
        assertThat(created).hasStatus(201);

        UUID id = equipmentIn(created).id();
        EquipmentResponse expected = new EquipmentResponse(
            id,
            "Camera",
            "desc",
            Category.CAMERA,
            List.of(),
            Map.of("res", "4k"),
            List.of("battery"),
            PRICING,
            "notes"
        );

        assertThat(created).bodyJson().convertTo(EquipmentResponse.class).isEqualTo(expected);
        assertThat(get(BASE_PATH + "/" + id))
            .hasStatus(200)
            .bodyJson().convertTo(EquipmentResponse.class).isEqualTo(expected);
    }

    @Test
    void returnsNotFoundForUnknownEquipment() {
        assertThat(get(BASE_PATH + "/" + UUID.randomUUID())).hasStatus(404);
    }

    @Test
    void rejectsInvalidEquipmentRequest() {
        assertThat(post(BASE_PATH, "{}"))
            .hasStatus(400)
            .bodyJson().hasPath("$.errors");
    }

    @Test
    void searchesAndFiltersEquipment() {
        createEquipment("Cam A", "video body", "CAMERA", "{\"mount\": \"E\", \"res\": \"4K\"}");
        createEquipment("Lens B", "wide lens", "LENS", "{\"mount\": \"RF\"}");

        assertThat(get(BASE_PATH))
            .hasStatus(200)
            .bodyJson().convertTo(list(EquipmentResponse.class))
            .extracting(EquipmentResponse::name)
            .containsExactlyInAnyOrder("Cam A", "Lens B");

        assertThat(get(BASE_PATH + "?category=LENS"))
            .hasStatus(200)
            .bodyJson().convertTo(list(EquipmentResponse.class))
            .extracting(EquipmentResponse::name)
            .containsExactly("Lens B");

        assertThat(get(BASE_PATH + "?query=video&spec=mount:e&spec=res:4k"))
            .hasStatus(200)
            .bodyJson().convertTo(list(EquipmentResponse.class))
            .extracting(EquipmentResponse::name)
            .containsExactly("Cam A");
    }

    @Test
    void addsAndListsUnitsForEquipment() {
        UUID equipmentId = equipmentIn(createEquipment("Camera", "desc", "CAMERA", "{}")).id();

        MvcTestResult created = addUnit(equipmentId, "CAM-001", "NEW");
        assertThat(created)
            .hasStatus(201)
            .bodyJson().convertTo(EquipmentUnitResponse.class)
            .satisfies(unit -> {
                assertThat(unit.id()).isNotNull();
                assertThat(unit.modelId()).isEqualTo(equipmentId);
                assertThat(unit.unitCode()).isEqualTo("CAM-001");
                assertThat(unit.condition()).isEqualTo(Condition.NEW);
            });

        assertThat(get(BASE_PATH + "/" + equipmentId + "/units"))
            .hasStatus(200)
            .bodyJson().convertTo(list(EquipmentUnitResponse.class))
            .extracting(EquipmentUnitResponse::unitCode, EquipmentUnitResponse::condition)
            .containsExactly(tuple("CAM-001", Condition.NEW));
    }

    @Test
    void rejectsDuplicateUnitCodeAsConflict() {
        UUID equipmentId = equipmentIn(createEquipment("Camera", "desc", "CAMERA", "{}")).id();
        addUnit(equipmentId, "CAM-001", "NEW");

        assertThat(addUnit(equipmentId, "CAM-001", "GOOD")).hasStatus(409);
    }

    @Test
    void returnsNotFoundForUnitsOfUnknownEquipment() {
        UUID unknownId = UUID.randomUUID();

        assertThat(addUnit(unknownId, "CAM-001", "NEW")).hasStatus(404);
        assertThat(get(BASE_PATH + "/" + unknownId + "/units")).hasStatus(404);
    }

    @Test
    void rejectsInvalidUnitRequest() {
        UUID equipmentId = equipmentIn(createEquipment("Camera", "desc", "CAMERA", "{}")).id();

        assertThat(post(BASE_PATH + "/" + equipmentId + "/units", "{}"))
            .hasStatus(400)
            .bodyJson().hasPath("$.errors");
    }

    @Test
    void requiresAuthentication() {
        assertThat(mockMvc.get().uri(BASE_PATH)).hasStatus(401);
    }

    private MvcTestResult createEquipment(final String name, final String description, final String category,
                                          final String specsJson) {
        return post(BASE_PATH, """
            {
                "name": "%s",
                "description": "%s",
                "category": "%s",
                "specifications": %s,
                "includedAccessories": ["battery"],
                "pricingDto": {
                    "dailyRate": 10.00,
                    "weekendRate": 15.00,
                    "deposit": 100.00,
                    "replacementValue": 500.00
                },
                "lendingInstructions": "notes"
            }
            """.formatted(name, description, category, specsJson));
    }

    private MvcTestResult addUnit(final UUID equipmentId, final String unitCode, final String condition) {
        return post(BASE_PATH + "/" + equipmentId + "/units", """
            {"unitCode": "%s", "condition": "%s"}
            """.formatted(unitCode, condition));
    }

    private MvcTestResult get(final String uri) {
        return mockMvc.get().uri(uri).with(user("alice")).exchange();
    }

    private MvcTestResult post(final String uri, final String body) {
        return mockMvc.post().uri(uri).with(user("alice")).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private static EquipmentResponse equipmentIn(final MvcTestResult result) {
        return assertThat(result).bodyJson().convertTo(EquipmentResponse.class).actual();
    }
}
