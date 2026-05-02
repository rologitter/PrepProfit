package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SupplierPriceRequest(
    @NotNull Long supplierId,
    @NotNull Long ingredientId,
    @NotNull @DecimalMin("0") BigDecimal pricePerUnit,
    @NotNull LocalDate effectiveDate,
    String notes
) {}
