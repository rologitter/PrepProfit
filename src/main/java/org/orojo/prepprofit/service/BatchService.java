package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.orojo.prepprofit.dto.request.BatchRequest;
import org.orojo.prepprofit.dto.response.BatchResponse;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.entity.*;
import org.orojo.prepprofit.entity.enums.TransactionType;
import org.orojo.prepprofit.exception.InsufficientStockException;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchService {

    private final ProductionBatchRepository batchRepository;
    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public BatchResponse create(BatchRequest request, String username) {
        Recipe recipe = recipeRepository.findByIdAndDeletedFalse(request.recipeId())
            .orElseThrow(() -> new ResourceNotFoundException("Recipe", request.recipeId()));

        User user = userRepository.findByUsername(username).orElse(null);

        // Validate stock for all ingredients before touching anything
        for (RecipeIngredient ri : recipe.getIngredients()) {
            BigDecimal required = ri.getQuantity().multiply(BigDecimal.valueOf(request.quantityProduced()));
            Ingredient ingredient = ri.getIngredient();
            if (ingredient.getCurrentStock() == null || ingredient.getCurrentStock().compareTo(required) < 0) {
                BigDecimal available = ingredient.getCurrentStock() != null ? ingredient.getCurrentStock() : BigDecimal.ZERO;
                throw new InsufficientStockException(ingredient.getName(), available, required);
            }
        }

        ProductionBatch batch = ProductionBatch.builder()
            .recipe(recipe)
            .batchDate(request.batchDate())
            .quantityProduced(request.quantityProduced())
            .notes(request.notes())
            .createdBy(user)
            .build();

        BigDecimal totalCost = BigDecimal.ZERO;

        for (RecipeIngredient ri : recipe.getIngredients()) {
            BigDecimal quantityUsed = ri.getQuantity().multiply(BigDecimal.valueOf(request.quantityProduced()));
            Ingredient ingredient = ingredientRepository.findById(ri.getIngredient().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", ri.getIngredient().getId()));
            BigDecimal costPerUnit = ingredient.getCostPerUnit() != null ? ingredient.getCostPerUnit() : BigDecimal.ZERO;
            BigDecimal lineCost = quantityUsed.multiply(costPerUnit);

            ingredient.setCurrentStock(ingredient.getCurrentStock().subtract(quantityUsed));
            ingredientRepository.save(ingredient);

            batch.getUsages().add(BatchIngredientUsage.builder()
                .batch(batch).ingredient(ingredient)
                .quantityUsed(quantityUsed).costPerUnit(costPerUnit).totalCost(lineCost)
                .build());

            transactionRepository.save(InventoryTransaction.builder()
                .ingredient(ingredient).type(TransactionType.BATCH_USE)
                .quantity(quantityUsed.negate()).unitCost(costPerUnit).totalCost(lineCost)
                .notes("Batch: " + recipe.getName()).createdBy(user)
                .build());

            totalCost = totalCost.add(lineCost);
        }

        batch.setTotalCost(totalCost);
        batch.setCostPerUnit(request.quantityProduced() > 0
            ? totalCost.divide(BigDecimal.valueOf(request.quantityProduced()), 4, RoundingMode.HALF_UP)
            : BigDecimal.ZERO);

        log.info("Created batch for recipe '{}', qty={}, cost={}", recipe.getName(), request.quantityProduced(), totalCost);
        return BatchResponse.from(batchRepository.save(batch));
    }

    public PageResponse<BatchResponse> findAll(Pageable pageable) {
        return PageResponse.from(batchRepository.findAllByOrderByBatchDateDesc(pageable).map(BatchResponse::from));
    }

    public BatchResponse findById(Long id) {
        return BatchResponse.from(batchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Batch", id)));
    }
}
