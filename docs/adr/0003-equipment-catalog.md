# 3. Equipment catalog

Date: 2026-12-29

## Context

BorrowHub needs an equipment catalog for camera gear. Catalog entries describe equipment models,
while physical units need to be tracked individually with a unit code and condition. Borrowers
also need to search and filter the catalog.

## Decision

- **Domain** splits catalog models (`Equipment` with `EquipmentId` and `EquipmentDetails`) from
  physical items (`EquipmentUnit`). IDs are created in `CatalogInteractor`.
- Specifications are stored as a `Map<String, String>` instead of separate subclasses per category.
  `Category` starts with `CAMERA`, `LENS` and `ACCESSORY`.
- Photos are stored as `PhotoReference` values instead of binary or Base64 data. Photo upload is
  not part of `POST /api/equipment` and will get its own endpoint later.
- **Persistence** maps domain models to flat JPA entities (`EquipmentEntity`, `EquipmentUnitEntity`)
  and stores photos, specifications and accessories with `@ElementCollection`. Filtering runs in the
  database via JPA `Specification`.
- **API** exposes `/api/equipment` and `/api/equipment/{id}/units` using separate request/response
  DTOs so the JSON and generated OpenAPI client stay flat. Specification filters are passed as
  repeated `spec=key:value` query parameters.

## Consequences

- Domain models stay plain Java, at the cost of mapping code in persistence and API adapters.
- New categories and specifications can be added without new subclasses or schema changes.
- Photo upload, editing catalog entries, manager role checks and date-based availability filtering
  are not included yet and will be added later.
