package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.WasteRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.WasteResponse;
import org.orojo.prepprofit.entity.*;
import org.orojo.prepprofit.entity.enums.TransactionType;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WasteService {

    private final WasteRecordRepository wasteRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductionBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public WasteResponse record(WasteRequest request, String username) {
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(request.ingredientId())
            .orElseThrow(() -> new ResourceNotFoundException("Ingredient", request.ingredientId()));
        User user = userRepository.findByUsername(username).orElse(null);

        ProductionBatch batch = null;
        if (request.batchId() != null) {
            batch = batchRepository.findById(request.batchId()).orElse(null);
        }

        BigDecimal costPerUnit = ingredient.getCostPerUnit() != null ? ingredient.getCostPerUnit() : BigDecimal.ZERO;
        BigDecimal costLost = request.quantityWasted().multiply(costPerUnit);

        BigDecimal currentStock = ingredient.getCurrentStock() != null ? ingredient.getCurrentStock() : BigDecimal.ZERO;
        BigDecimal newStock = currentStock.subtract(request.quantityWasted());
        ingredient.setCurrentStock(newStock.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newStock);
        ingredientRepository.save(ingredient);

        WasteRecord waste = WasteRecord.builder()
            .ingredient(ingredient).batch(batch)
            .quantityWasted(request.quantityWasted())
            .reason(request.reason()).wasteDate(request.wasteDate())
            .costLost(costLost).notes(request.notes()).recordedBy(user)
            .build();

        transactionRepository.save(InventoryTransaction.builder()
            .ingredient(ingredient).type(TransactionType.WASTE)
            .quantity(request.quantityWasted().negate()).unitCost(costPerUnit).totalCost(costLost)
            .notes("Waste: " + request.reason().name()).createdBy(user)
            .build());

        return WasteResponse.from(wasteRepository.save(waste));
    }

    public PageResponse<WasteResponse> findAll(Pageable pageable) {
        return PageResponse.from(wasteRepository.findAllByOrderByWasteDateDesc(pageable).map(WasteResponse::from));
    }
}
