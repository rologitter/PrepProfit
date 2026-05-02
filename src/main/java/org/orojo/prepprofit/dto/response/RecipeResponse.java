package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.Recipe;
import org.orojo.prepprofit.entity.RecipeIngredient;
import org.orojo.prepprofit.entity.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RecipeResponse(
    Long id,
    String name,
    String description,
    Integer servings,
    Integer prepTimeMinutes,
    Integer cookTimeMinutes,
    BigDecimal sellingPrice,
    String category,
    String instructions,
    List<RecipeIngredientResponse> ingredients,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public record RecipeIngredientResponse(
        Long id,
        Long ingredientId,
        String ingredientName,
        BigDecimal quantity,
        UnitOfMeasure unit,
        String notes
    ) {
        public static RecipeIngredientResponse from(RecipeIngredient ri) {
            return new RecipeIngredientResponse(
                ri.getId(),
                ri.getIngredient().getId(), ri.getIngredient().getName(),
                ri.getQuantity(), ri.getUnit(), ri.getNotes()
            );
        }
    }

    public static RecipeResponse from(Recipe r) {
        return new RecipeResponse(
            r.getId(), r.getName(), r.getDescription(),
            r.getServings(), r.getPrepTimeMinutes(), r.getCookTimeMinutes(),
            r.getSellingPrice(), r.getCategory(), r.getInstructions(),
            r.getIngredients().stream().map(RecipeIngredientResponse::from).toList(),
            r.isActive(), r.getCreatedAt(), r.getUpdatedAt()
        );
    }
}
