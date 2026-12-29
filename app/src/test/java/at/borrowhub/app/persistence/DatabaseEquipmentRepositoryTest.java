package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.CatalogFilter;
import at.borrowhub.domain.equipment.EquipmentRepository;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.PhotoReference;
import at.borrowhub.domain.equipment.model.Pricing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DatabaseEquipmentRepositoryTest {

    private static final Pricing PRICING = new Pricing(
        new BigDecimal("10.00"),
        new BigDecimal("15.00"),
        new BigDecimal("100.00"),
        new BigDecimal("500.00")
    );

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentJpaRepository jpaRepository;

    @BeforeEach
    void deleteEquipment() {
        jpaRepository.deleteAll();
    }

    @Test
    void storesAndFindsEquipmentById() {
        Equipment camera = equipment("Camera", "desc", Category.CAMERA, Map.of("res", "4k"));

        equipmentRepository.add(camera);

        assertThat(equipmentRepository.existsById(camera.id())).isTrue();
        assertThat(equipmentRepository.findById(camera.id())).contains(camera);
    }

    @Test
    void findsNothingForUnknownEquipment() {
        EquipmentId unknownId = new EquipmentId(UUID.randomUUID());

        assertThat(equipmentRepository.existsById(unknownId)).isFalse();
        assertThat(equipmentRepository.findById(unknownId)).isEmpty();
    }

    @Test
    void returnsAllEquipmentForEmptyOrBlankFilter() {
        Equipment camera = equipment("Camera", "desc", Category.CAMERA, Map.of("res", "4k"));
        Equipment lens = equipment("Lens", "desc", Category.LENS, Map.of("mount", "E"));
        equipmentRepository.add(camera);
        equipmentRepository.add(lens);

        assertThat(equipmentRepository.findAll(emptyFilter()))
            .containsExactlyInAnyOrder(camera, lens);
        assertThat(equipmentRepository.findAll(new CatalogFilter("   ", null, Map.of())))
            .containsExactlyInAnyOrder(camera, lens);
    }

    private CatalogFilter emptyFilter() {
        return new CatalogFilter(null, null, Map.of());
    }

    @Test
    void filtersEquipmentByQueryInNameOrDescription() {
        Equipment camera = equipment("Cam A", "body for video", Category.CAMERA, Map.of("res", "4k"));
        Equipment lens = equipment("Lens B", "wide angle", Category.LENS, Map.of("mount", "E"));
        equipmentRepository.add(camera);
        equipmentRepository.add(lens);

        assertThat(equipmentRepository.findAll(new CatalogFilter("cam", null, Map.of())))
            .containsExactly(camera);
        assertThat(equipmentRepository.findAll(new CatalogFilter("WIDE", null, Map.of())))
            .containsExactly(lens);
    }

    @Test
    void filtersEquipmentByCategory() {
        Equipment camera = equipment("Camera", "desc", Category.CAMERA, Map.of("res", "4k"));
        Equipment lens = equipment("Lens", "desc", Category.LENS, Map.of("mount", "E"));
        equipmentRepository.add(camera);
        equipmentRepository.add(lens);

        assertThat(equipmentRepository.findAll(new CatalogFilter(null, Category.LENS, Map.of())))
            .containsExactly(lens);
    }

    @Test
    void filtersEquipmentBySpecifications() {
        Equipment cam4k = equipment("Cam A", "desc", Category.CAMERA, Map.of("mount", "E", "res", "4K"));
        Equipment camHd = equipment("Cam B", "desc", Category.CAMERA, Map.of("mount", "E", "res", "1080p"));
        equipmentRepository.add(cam4k);
        equipmentRepository.add(camHd);

        assertThat(equipmentRepository.findAll(new CatalogFilter(null, null, Map.of("mount", "e", "res", "4k"))))
            .containsExactly(cam4k);
    }

    @Test
    void combinesQueryCategoryAndSpecifications() {
        Equipment match = equipment("Pro Cam", "video", Category.CAMERA, Map.of("mount", "E"));
        Equipment wrongSpec = equipment("Pro Cam", "video", Category.CAMERA, Map.of("mount", "RF"));
        Equipment wrongCategory = equipment("Pro Lens", "video", Category.LENS, Map.of("mount", "E"));
        equipmentRepository.add(match);
        equipmentRepository.add(wrongSpec);
        equipmentRepository.add(wrongCategory);

        CatalogFilter filter = new CatalogFilter("pro", Category.CAMERA, Map.of("mount", "E"));

        assertThat(equipmentRepository.findAll(filter)).containsExactly(match);
        assertThat(equipmentRepository.findAll(new CatalogFilter("unknown", Category.CAMERA, Map.of())))
            .isEmpty();
    }

    private static Equipment equipment(final String name, final String description, final Category category,
                                       final Map<String, String> specs) {
        return new Equipment(
            new EquipmentId(UUID.randomUUID()),
            new EquipmentDetails(
                name,
                description,
                category,
                List.of(new PhotoReference("photo1.jpg")),
                specs,
                List.of("battery"),
                PRICING,
                "notes"
            )
        );
    }
}
