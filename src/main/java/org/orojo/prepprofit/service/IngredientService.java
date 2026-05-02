package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.IngredientRequest;
import org.orojo.prepprofit.dto.response.IngredientResponse;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.exception.DuplicateResourceException;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.IngredientRepository;
import org.orojo.prepprofit.repository.SupplierRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final SupplierRepository supplierRepository;

    public PageResponse<IngredientResponse> findAll(Pageable pageable) {
        return PageResponse.from(ingredientRepository.findByDeletedFalse(pageable).map(IngredientResponse::from));
    }

    public IngredientResponse findById(Long id) {
        return IngredientResponse.from(getOrThrow(id));
    }

    @Transactional
    public IngredientResponse create(IngredientRequest request) {
        if (ingredientRepository.existsByNameIgnoreCaseAndDeletedFalse(request.name())) {
            throw new DuplicateResourceException("Ingredient already exists: " + request.name());
        }
        return IngredientResponse.from(ingredientRepository.save(mapToEntity(new Ingredient(), request)));
    }

    @Transactional
    public IngredientResponse update(Long id, IngredientRequest request) {
        Ingredient ingredient = getOrThrow(id);
        return IngredientResponse.from(ingredientRepository.save(mapToEntity(ingredient, request)));
    }

    @Transactional
    public void delete(Long id) {
        Ingredient ingredient = getOrThrow(id);
        ingredient.setDeleted(true);
        ingredientRepository.save(ingredient);
    }

    public List<IngredientResponse> findLowStock() {
        return ingredientRepository.findLowStockIngredients().stream().map(IngredientResponse::from).toList();
    }

    public List<IngredientResponse> findExpiringSoon(int days) {
        return ingredientRepository.findExpiringBefore(LocalDate.now().plusDays(days))
            .stream().map(IngredientResponse::from).toList();
    }

    public Ingredient getOrThrow(Long id) {
        return ingredientRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ingredient", id));
    }

    private Ingredient mapToEntity(Ingredient ingredient, IngredientRequest request) {
        ingredient.setName(request.name());
        ingredient.setUnit(request.unit());
        ingredient.setCurrentStock(request.currentStock());
        ingredient.setMinimumStock(request.minimumStock());
        ingredient.setCostPerUnit(request.costPerUnit());
        ingredient.setCategory(request.category());
        ingredient.setExpirationDate(request.expirationDate());
        ingredient.setSku(request.sku());
        ingredient.setNotes(request.notes());
        if (request.supplierId() != null) {
            ingredient.setSupplier(supplierRepository.findByIdAndDeletedFalse(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", request.supplierId())));
        } else {
            ingredient.setSupplier(null);
        }
        return ingredient;
    }
}
