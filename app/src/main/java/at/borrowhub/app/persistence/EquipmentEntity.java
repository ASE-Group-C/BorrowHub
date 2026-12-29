package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.PhotoReference;
import at.borrowhub.domain.equipment.model.Pricing;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "equipment")
class EquipmentEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @ElementCollection
    @CollectionTable(name = "equipment_photo")
    private List<String> photos;

    @ElementCollection
    @CollectionTable(name = "equipment_specification")
    private Map<String, String> specifications;

    @ElementCollection
    @CollectionTable(name = "equipment_accessory")
    private List<String> includedAccessories;

    @Column
    private BigDecimal dailyRate;

    @Column
    private BigDecimal weekendRate;

    @Column
    private BigDecimal deposit;

    @Column
    private BigDecimal replacementValue;

    @Column
    private String lendingInstructions;

    protected EquipmentEntity() {
    }

    static EquipmentEntity from(final Equipment equipment) {
        EquipmentEntity entity = new EquipmentEntity();
        entity.id = equipment.id().id();
        entity.name = equipment.name();
        entity.description = equipment.description();
        entity.category = equipment.category();
        entity.photos = equipment.photos().stream()
            .map(PhotoReference::value)
            .toList();
        entity.specifications = equipment.specifications();
        entity.includedAccessories = equipment.includedAccessories();
        entity.dailyRate = equipment.pricing().dailyRate();
        entity.weekendRate = equipment.pricing().weekendRate();
        entity.deposit = equipment.pricing().deposit();
        entity.replacementValue = equipment.pricing().replacementValue();
        entity.lendingInstructions = equipment.lendingInstructions();
        return entity;
    }

    static Equipment toEquipment(final EquipmentEntity entity) {
        List<PhotoReference> photos = entity.photos.stream()
            .map(PhotoReference::new)
            .toList();
        Map<String, String> specifications = Map.copyOf(entity.specifications);
        List<String> includedAccessories = List.copyOf(entity.includedAccessories);

        return new Equipment(
            new EquipmentId(entity.id),
            new EquipmentDetails(
                entity.name,
                entity.description,
                entity.category,
                photos,
                specifications,
                includedAccessories,
                toPricing(entity),
                entity.lendingInstructions
            )
        );
    }

    private static Pricing toPricing(final EquipmentEntity entity) {
        return new Pricing(
            entity.dailyRate,
            entity.weekendRate,
            entity.deposit,
            entity.replacementValue
        );
    }
}
