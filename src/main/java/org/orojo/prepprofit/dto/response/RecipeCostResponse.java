package org.orojo.prepprofit.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record RecipeCostResponse(
    Long recipeId,
    String recipeName,
    Integer servings,
    BigDecimal sellingPrice,
    BigDecimal totalIngredientCost,
    BigDecimal costPerServing,
    BigDecimal grossProfitPerServing,
    BigDecimal foodCostPercentage,
    List<IngredientCostLine> ingredientBreakdown
) {
    public record IngredientCostLine(
        Long ingredientId,
        String ingredientName,
        BigDecimal quantity,
        String unit,
        BigDecimal costPerUnit,
        BigDecimal lineCost
    ) {}
}
