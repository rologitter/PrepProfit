package org.orojo.prepprofit.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.orojo.prepprofit.entity.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.util.List;

public record RecipeRequest(
    @NotBlank @Size(max = 100) String name,
    String description,
    @NotNull @Min(1) Integer servings,
    Integer prepTimeMinutes,
    Integer cookTimeMinutes,
    @DecimalMin("0") BigDecimal sellingPrice,
    @Size(max = 50) String category,
    String instructions,
    @NotEmpty @Valid List<RecipeIngredientItem> ingredients
) {
    public record RecipeIngredientItem(
        @NotNull Long ingredientId,
        @NotNull @DecimalMin("0.001") BigDecimal quantity,
        @NotNull UnitOfMeasure unit,
        String notes
    ) {}
}
