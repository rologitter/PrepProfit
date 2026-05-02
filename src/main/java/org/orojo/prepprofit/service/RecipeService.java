package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.RecipeRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.RecipeCostResponse;
import org.orojo.prepprofit.dto.response.RecipeResponse;
import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.entity.Recipe;
import org.orojo.prepprofit.entity.RecipeIngredient;
import org.orojo.prepprofit.exception.DuplicateResourceException;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.IngredientRepository;
import org.orojo.prepprofit.repository.RecipeRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;

    public PageResponse<RecipeResponse> findAll(Pageable pageable) {
        return PageResponse.from(recipeRepository.findByDeletedFalse(pageable).map(RecipeResponse::from));
    }

    public RecipeResponse findById(Long id) {
        return RecipeResponse.from(getOrThrow(id));
    }

    @Transactional
    public RecipeResponse create(RecipeRequest request) {
        if (recipeRepository.existsByNameIgnoreCaseAndDeletedFalse(request.name())) {
            throw new DuplicateResourceException("Recipe already exists: " + request.name());
        }
        return RecipeResponse.from(recipeRepository.save(buildRecipe(new Recipe(), request)));
    }

    @Transactional
    public RecipeResponse update(Long id, RecipeRequest request) {
        Recipe recipe = getOrThrow(id);
        recipe.getIngredients().clear();
        return RecipeResponse.from(recipeRepository.save(buildRecipe(recipe, request)));
    }

    @Transactional
    public void delete(Long id) {
        Recipe recipe = getOrThrow(id);
        recipe.setDeleted(true);
        recipeRepository.save(recipe);
    }

    public RecipeCostResponse getCostAnalysis(Long id) {
        Recipe recipe = getOrThrow(id);

        List<RecipeCostResponse.IngredientCostLine> lines = recipe.getIngredients().stream().map(ri -> {
            BigDecimal costPerUnit = ri.getIngredient().getCostPerUnit() != null
                ? ri.getIngredient().getCostPerUnit() : BigDecimal.ZERO;
            BigDecimal lineCost = ri.getQuantity().multiply(costPerUnit);
            return new RecipeCostResponse.IngredientCostLine(
                ri.getIngredient().getId(), ri.getIngredient().getName(),
                ri.getQuantity(), ri.getUnit().name(), costPerUnit, lineCost
            );
        }).toList();

        BigDecimal totalCost = lines.stream()
            .map(RecipeCostResponse.IngredientCostLine::lineCost)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal servings = BigDecimal.valueOf(recipe.getServings());
        BigDecimal costPerServing = servings.compareTo(BigDecimal.ZERO) > 0
            ? totalCost.divide(servings, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        BigDecimal sellingPrice = recipe.getSellingPrice() != null ? recipe.getSellingPrice() : BigDecimal.ZERO;
        BigDecimal profit = sellingPrice.subtract(costPerServing);
        BigDecimal foodCostPct = sellingPrice.compareTo(BigDecimal.ZERO) > 0
            ? costPerServing.divide(sellingPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
            : BigDecimal.ZERO;

        return new RecipeCostResponse(recipe.getId(), recipe.getName(), recipe.getServings(),
            sellingPrice, totalCost, costPerServing, profit, foodCostPct, lines);
    }

    public Recipe getOrThrow(Long id) {
        return recipeRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Recipe", id));
    }

    private Recipe buildRecipe(Recipe recipe, RecipeRequest request) {
        recipe.setName(request.name());
        recipe.setDescription(request.description());
        recipe.setServings(request.servings());
        recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        recipe.setCookTimeMinutes(request.cookTimeMinutes());
        recipe.setSellingPrice(request.sellingPrice());
        recipe.setCategory(request.category());
        recipe.setInstructions(request.instructions());

        List<RecipeIngredient> ingredients = request.ingredients().stream().map(item -> {
            Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(item.ingredientId())
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", item.ingredientId()));
            return RecipeIngredient.builder()
                .recipe(recipe).ingredient(ingredient)
                .quantity(item.quantity()).unit(item.unit()).notes(item.notes())
                .build();
        }).toList();
        recipe.getIngredients().addAll(ingredients);
        return recipe;
    }
}
