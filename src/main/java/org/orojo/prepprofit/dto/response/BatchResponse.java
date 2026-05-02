package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.BatchIngredientUsage;
import org.orojo.prepprofit.entity.ProductionBatch;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BatchResponse(
    Long id,
    Long recipeId,
    String recipeName,
    LocalDate batchDate,
    Integer quantityProduced,
    String notes,
    BigDecimal totalCost,
    BigDecimal costPerUnit,
    String createdByUsername,
    List<UsageLineResponse> usages,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record UsageLineResponse(
        Long ingredientId,
        String ingredientName,
        BigDecimal quantityUsed,
        String unit,
        BigDecimal costPerUnit,
        BigDecimal totalCost
    ) {
        public static UsageLineResponse from(BatchIngredientUsage u) {
            return new UsageLineResponse(
                u.getIngredient().getId(), u.getIngredient().getName(),
                u.getQuantityUsed(), u.getIngredient().getUnit().name(),
                u.getCostPerUnit(), u.getTotalCost()
            );
        }
    }

    public static BatchResponse from(ProductionBatch b) {
        return new BatchResponse(
            b.getId(),
            b.getRecipe().getId(), b.getRecipe().getName(),
            b.getBatchDate(), b.getQuantityProduced(),
            b.getNotes(), b.getTotalCost(), b.getCostPerUnit(),
            b.getCreatedBy() != null ? b.getCreatedBy().getUsername() : null,
            b.getUsages().stream().map(UsageLineResponse::from).toList(),
            b.getCreatedAt(), b.getUpdatedAt()
        );
    }
}
