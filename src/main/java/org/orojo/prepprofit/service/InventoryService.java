package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.InventoryTransactionRequest;
import org.orojo.prepprofit.dto.response.InventoryTransactionResponse;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.entity.InventoryTransaction;
import org.orojo.prepprofit.entity.User;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.IngredientRepository;
import org.orojo.prepprofit.repository.InventoryTransactionRepository;
import org.orojo.prepprofit.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryTransactionRepository transactionRepository;
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;

    @Transactional
    public InventoryTransactionResponse recordTransaction(InventoryTransactionRequest request, String username) {
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(request.ingredientId())
            .orElseThrow(() -> new ResourceNotFoundException("Ingredient", request.ingredientId()));
        User user = userRepository.findByUsername(username).orElse(null);

        BigDecimal unitCost = request.unitCost() != null ? request.unitCost()
            : (ingredient.getCostPerUnit() != null ? ingredient.getCostPerUnit() : BigDecimal.ZERO);
        BigDecimal totalCost = request.quantity().multiply(unitCost);

        BigDecimal currentStock = ingredient.getCurrentStock() != null ? ingredient.getCurrentStock() : BigDecimal.ZERO;
        switch (request.type()) {
            case PURCHASE, ADJUSTMENT_IN -> ingredient.setCurrentStock(currentStock.add(request.quantity()));
            case ADJUSTMENT_OUT -> ingredient.setCurrentStock(currentStock.subtract(request.quantity()));
            default -> { /* BATCH_USE and WASTE are managed by their own services */ }
        }
        ingredientRepository.save(ingredient);

        InventoryTransaction tx = InventoryTransaction.builder()
            .ingredient(ingredient).type(request.type())
            .quantity(request.quantity()).unitCost(unitCost).totalCost(totalCost)
            .notes(request.notes()).createdBy(user)
            .build();

        return InventoryTransactionResponse.from(transactionRepository.save(tx));
    }

    public PageResponse<InventoryTransactionResponse> findAll(Pageable pageable) {
        return PageResponse.from(transactionRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map(InventoryTransactionResponse::from));
    }

    public PageResponse<InventoryTransactionResponse> findByIngredient(Long ingredientId, Pageable pageable) {
        return PageResponse.from(transactionRepository.findByIngredientIdOrderByCreatedAtDesc(ingredientId, pageable)
            .map(InventoryTransactionResponse::from));
    }
}
