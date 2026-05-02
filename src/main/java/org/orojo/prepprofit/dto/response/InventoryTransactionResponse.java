package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.InventoryTransaction;
import org.orojo.prepprofit.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InventoryTransactionResponse(
    Long id,
    Long ingredientId,
    String ingredientName,
    TransactionType type,
    BigDecimal quantity,
    String unit,
    BigDecimal unitCost,
    BigDecimal totalCost,
    String notes,
    Long referenceId,
    String referenceType,
    String createdByUsername,
    LocalDateTime createdAt
) {
    public static InventoryTransactionResponse from(InventoryTransaction t) {
        return new InventoryTransactionResponse(
            t.getId(),
            t.getIngredient().getId(), t.getIngredient().getName(),
            t.getType(), t.getQuantity(), t.getIngredient().getUnit().name(),
            t.getUnitCost(), t.getTotalCost(), t.getNotes(),
            t.getReferenceId(), t.getReferenceType(),
            t.getCreatedBy() != null ? t.getCreatedBy().getUsername() : null,
            t.getCreatedAt()
        );
    }
}
