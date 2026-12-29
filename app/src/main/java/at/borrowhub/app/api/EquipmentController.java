package at.borrowhub.app.api;

import at.borrowhub.domain.equipment.CatalogFilter;
import at.borrowhub.domain.equipment.CatalogInteractor;
import at.borrowhub.domain.equipment.model.Category;
import at.borrowhub.domain.equipment.model.Condition;
import at.borrowhub.domain.equipment.model.Equipment;
import at.borrowhub.domain.equipment.model.EquipmentDetails;
import at.borrowhub.domain.equipment.model.EquipmentId;
import at.borrowhub.domain.equipment.model.EquipmentUnit;
import at.borrowhub.domain.equipment.model.PhotoReference;
import at.borrowhub.domain.equipment.model.Pricing;
import at.borrowhub.domain.equipment.model.UnitCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(EquipmentController.BASE_PATH)
public class EquipmentController {

    public static final String BASE_PATH = ApiPaths.API_PATH + "/equipment";
    private static final String UNITS_PATH = "/{id}/units";

    private final CatalogInteractor catalogInteractor;

    public EquipmentController(CatalogInteractor catalogInteractor) {
        this.catalogInteractor = catalogInteractor;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse createEquipment(@Valid @RequestBody CreateEquipmentRequest request) {
        Equipment equipment = catalogInteractor.addEquipment(request.toEquipmentDetails());
        return EquipmentResponse.from(equipment);
    }

    @GetMapping
    public List<EquipmentResponse> getEquipments(
        @RequestParam(name = "query", required = false) String query,
        @RequestParam(name = "category", required = false) Category category,
        @RequestParam(name = "spec", required = false) List<String> specs) {
        CatalogFilter filter = new CatalogFilter(query, category, parseSpecifications(specs));
        return catalogInteractor.searchEquipment(filter).stream()
            .map(EquipmentResponse::from)
            .toList();
    }

    @GetMapping("/{id}")
    public EquipmentResponse getEquipment(@PathVariable("id") UUID id) {
        return catalogInteractor.getEquipment(new EquipmentId(id))
            .map(EquipmentResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping(UNITS_PATH)
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentUnitResponse createEquipmentUnit(@PathVariable("id") UUID id,
                                                     @Valid @RequestBody CreateEquipmentUnitRequest request) {
        EquipmentUnit unit = catalogInteractor.addUnit(
            new EquipmentId(id),
            new UnitCode(request.unitCode()),
            request.condition()
        );
        return EquipmentUnitResponse.from(unit);
    }

    @GetMapping(UNITS_PATH)
    public List<EquipmentUnitResponse> getEquipmentUnits(@PathVariable("id") UUID id) {
        return catalogInteractor.getUnits(new EquipmentId(id)).stream()
            .map(EquipmentUnitResponse::from)
            .toList();
    }

    private static Map<String, String> parseSpecifications(List<String> specs) {
        if (specs == null || specs.isEmpty()) {
            return Map.of();
        }
        Map<String, String> result = new HashMap<>();
        for (String spec : specs) {
            String[] parts = spec.split(":", 2);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid spec format, expected key:value");
            }
            result.put(parts[0].trim(), parts[1].trim());
        }
        return result;
    }

    public record CreateEquipmentRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotNull(message = "Description is required")
        String description,

        @NotNull(message = "Category is required")
        Category category,

        Map<String, String> specifications,

        List<String> includedAccessories,

        @NotNull(message = "Pricing is required")
        @Valid
        PricingDto pricingDto,

        String lendingInstructions
    ) {

        EquipmentDetails toEquipmentDetails() {
            return new EquipmentDetails(
                name,
                description,
                category,
                List.of(),
                specifications == null ? Map.of() : specifications,
                includedAccessories == null ? List.of() : includedAccessories,
                pricingDto.toPricing(),
                lendingInstructions
            );
        }
    }

    public record EquipmentResponse(
        UUID id,
        String name,
        String description,
        Category category,
        List<String> photos,
        Map<String, String> specifications,
        List<String> includedAccessories,
        PricingDto pricingDto,
        String lendingInstructions
    ) {

        static EquipmentResponse from(final Equipment equipment) {
            return new EquipmentResponse(
                equipment.id().id(),
                equipment.name(),
                equipment.description(),
                equipment.category(),
                equipment.photos().stream().map(PhotoReference::value).toList(),
                equipment.specifications(),
                equipment.includedAccessories(),
                PricingDto.from(equipment.pricing()),
                equipment.lendingInstructions()
            );
        }
    }

    public record PricingDto(
        @NotNull(message = "Daily rate is required")
        @Positive(message = "Daily rate must be positive")
        BigDecimal dailyRate,

        @NotNull(message = "Weekend rate is required")
        @PositiveOrZero(message = "Weekend rate must not be negative")
        BigDecimal weekendRate,

        @NotNull(message = "Deposit is required")
        @PositiveOrZero(message = "Deposit must not be negative")
        BigDecimal deposit,

        @NotNull(message = "Replacement value is required")
        @PositiveOrZero(message = "Replacement value must not be negative")
        BigDecimal replacementValue
    ) {

        Pricing toPricing() {
            return new Pricing(dailyRate, weekendRate, deposit, replacementValue);
        }

        static PricingDto from(final Pricing pricing) {
            return new PricingDto(
                pricing.dailyRate(),
                pricing.weekendRate(),
                pricing.deposit(),
                pricing.replacementValue()
            );
        }
    }

    public record CreateEquipmentUnitRequest(
        @NotBlank(message = "Unit code is required")
        String unitCode,

        @NotNull(message = "Condition is required")
        Condition condition
    ) {
    }

    public record EquipmentUnitResponse(
        UUID id,
        UUID modelId,
        String unitCode,
        Condition condition
    ) {

        static EquipmentUnitResponse from(final EquipmentUnit unit) {
            return new EquipmentUnitResponse(
                unit.id().id(),
                unit.modelId().id(),
                unit.unitCode().value(),
                unit.condition()
            );
        }
    }
}
