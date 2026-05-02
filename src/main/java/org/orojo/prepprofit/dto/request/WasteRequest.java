package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.orojo.prepprofit.entity.enums.WasteReason;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WasteRequest(
    @NotNull Long ingredientId,
    Long batchId,
    @NotNull @DecimalMin("0.001") BigDecimal quantityWasted,
    @NotNull WasteReason reason,
    @NotNull LocalDate wasteDate,
    String notes
) {}
