package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.orojo.prepprofit.entity.enums.IngredientCategory;
import org.orojo.prepprofit.entity.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IngredientRequest(
    @NotBlank @Size(max = 100) String name,
    @NotNull UnitOfMeasure unit,
    @NotNull @DecimalMin("0") BigDecimal currentStock,
    @NotNull @DecimalMin("0") BigDecimal minimumStock,
    @NotNull @DecimalMin("0") BigDecimal costPerUnit,
    IngredientCategory category,
    Long supplierId,
    LocalDate expirationDate,
    String sku,
    String notes
) {}
