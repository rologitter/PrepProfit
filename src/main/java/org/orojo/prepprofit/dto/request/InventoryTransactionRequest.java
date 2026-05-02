package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.orojo.prepprofit.entity.enums.TransactionType;

import java.math.BigDecimal;

public record InventoryTransactionRequest(
    @NotNull Long ingredientId,
    @NotNull TransactionType type,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    @DecimalMin("0") BigDecimal unitCost,
    String notes
) {}
