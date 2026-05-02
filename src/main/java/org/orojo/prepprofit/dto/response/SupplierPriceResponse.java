package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.SupplierPrice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SupplierPriceResponse(
    Long id,
    Long supplierId,
    String supplierName,
    Long ingredientId,
    String ingredientName,
    BigDecimal pricePerUnit,
    LocalDate effectiveDate,
    String notes,
    LocalDateTime createdAt
) {
    public static SupplierPriceResponse from(SupplierPrice sp) {
        return new SupplierPriceResponse(
            sp.getId(),
            sp.getSupplier().getId(), sp.getSupplier().getName(),
            sp.getIngredient().getId(), sp.getIngredient().getName(),
            sp.getPricePerUnit(), sp.getEffectiveDate(),
            sp.getNotes(), sp.getCreatedAt()
        );
    }
}
