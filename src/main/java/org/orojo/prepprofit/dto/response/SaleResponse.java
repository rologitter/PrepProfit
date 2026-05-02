package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.Sale;
import org.orojo.prepprofit.entity.enums.SaleChannel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SaleResponse(
    Long id,
    Long recipeId,
    String recipeName,
    Integer quantitySold,
    LocalDate saleDate,
    BigDecimal unitPrice,
    BigDecimal totalRevenue,
    SaleChannel channel,
    String notes,
    String createdByUsername,
    LocalDateTime createdAt
) {
    public static SaleResponse from(Sale s) {
        return new SaleResponse(
            s.getId(),
            s.getRecipe().getId(), s.getRecipe().getName(),
            s.getQuantitySold(), s.getSaleDate(),
            s.getUnitPrice(), s.getTotalRevenue(),
            s.getChannel(), s.getNotes(),
            s.getCreatedBy() != null ? s.getCreatedBy().getUsername() : null,
            s.getCreatedAt()
        );
    }
}
