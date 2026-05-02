package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.orojo.prepprofit.entity.enums.SaleChannel;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaleRequest(
    @NotNull Long recipeId,
    @NotNull @Min(1) Integer quantitySold,
    @NotNull LocalDate saleDate,
    @NotNull @DecimalMin("0") BigDecimal unitPrice,
    SaleChannel channel,
    String notes
) {}
