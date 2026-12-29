package at.borrowhub.app.persistence;

import at.borrowhub.domain.equipment.CatalogFilter;
import at.borrowhub.domain.equipment.EquipmentRepository;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentId;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.MapJoin;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
class DatabaseEquipmentRepository implements EquipmentRepository {

    private final EquipmentJpaRepository equipmentJpaRepository;

    DatabaseEquipmentRepository(EquipmentJpaRepository equipmentJpaRepository) {
        this.equipmentJpaRepository = equipmentJpaRepository;
    }

    @Override
    public boolean existsById(EquipmentId id) {
        return equipmentJpaRepository.existsById(id.id());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Equipment> findById(EquipmentId id) {
        return equipmentJpaRepository.findById(id.id()).map(EquipmentEntity::toEquipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipment> findAll(CatalogFilter filter) {
        return equipmentJpaRepository.findAll(new EquipmentSpecification(filter)).stream()
            .map(EquipmentEntity::toEquipment)
            .toList();
    }

    private record EquipmentSpecification(CatalogFilter filter) implements Specification<EquipmentEntity> {

        @Override
        public Predicate toPredicate(Root<EquipmentEntity> root,
                                     CriteriaQuery<?> query,
                                     CriteriaBuilder criteriaBuilder) {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.query() != null && !filter.query().isBlank()) {
                final String searchQuery = "%" + filter.query().trim().toLowerCase(Locale.ROOT) + "%";

                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchQuery);
                Predicate descriptionPredicate =
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchQuery);
                predicates.add(criteriaBuilder.or(namePredicate, descriptionPredicate));
            }
            if (filter.category() != null) {
                predicates.add(criteriaBuilder.equal(root.get("category"), filter.category()));
            }
            if (filter.specifications() != null && !filter.specifications().isEmpty()) {
                filter.specifications().forEach((key, value) -> {
                    MapJoin<EquipmentEntity, String, String> spec = root.joinMap("specifications");
                    predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(spec.key()), key.toLowerCase(Locale.ROOT)));
                    predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(spec.value()), value.toLowerCase(Locale.ROOT)));
                });
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        }
    }

    @Override
    public Equipment add(Equipment equipment) {
        EquipmentEntity saved = equipmentJpaRepository.saveAndFlush(EquipmentEntity.from(equipment));
        return EquipmentEntity.toEquipment(saved);
    }
}
