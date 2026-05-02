package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.entity.enums.IngredientCategory;
import org.orojo.prepprofit.entity.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record IngredientResponse(
    Long id,
    String name,
    UnitOfMeasure unit,
    BigDecimal currentStock,
    BigDecimal minimumStock,
    BigDecimal costPerUnit,
    IngredientCategory category,
    Long supplierId,
    String supplierName,
    LocalDate expirationDate,
    String sku,
    String notes,
    boolean active,
    boolean lowStock,
    boolean expiringSoon,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static IngredientResponse from(Ingredient i) {
        boolean lowStock = i.getCurrentStock() != null && i.getMinimumStock() != null
            && i.getCurrentStock().compareTo(i.getMinimumStock()) <= 0;
        boolean expiringSoon = i.getExpirationDate() != null
            && i.getExpirationDate().isBefore(LocalDate.now().plusDays(7));
        return new IngredientResponse(
            i.getId(), i.getName(), i.getUnit(),
            i.getCurrentStock(), i.getMinimumStock(), i.getCostPerUnit(),
            i.getCategory(),
            i.getSupplier() != null ? i.getSupplier().getId() : null,
            i.getSupplier() != null ? i.getSupplier().getName() : null,
            i.getExpirationDate(), i.getSku(), i.getNotes(), i.isActive(),
            lowStock, expiringSoon, i.getCreatedAt(), i.getUpdatedAt()
        );
    }
}
