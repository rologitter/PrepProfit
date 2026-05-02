package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BatchRequest(
    @NotNull Long recipeId,
    @NotNull LocalDate batchDate,
    @NotNull @Min(1) Integer quantityProduced,
    String notes
) {}
