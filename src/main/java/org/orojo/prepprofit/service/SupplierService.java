package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.SupplierPriceRequest;
import org.orojo.prepprofit.dto.request.SupplierRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.SupplierPriceResponse;
import org.orojo.prepprofit.dto.response.SupplierResponse;
import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.entity.Supplier;
import org.orojo.prepprofit.entity.SupplierPrice;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.IngredientRepository;
import org.orojo.prepprofit.repository.SupplierPriceRepository;
import org.orojo.prepprofit.repository.SupplierRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierPriceRepository supplierPriceRepository;
    private final IngredientRepository ingredientRepository;

    public PageResponse<SupplierResponse> findAll(Pageable pageable) {
        return PageResponse.from(supplierRepository.findByDeletedFalse(pageable).map(SupplierResponse::from));
    }

    public SupplierResponse findById(Long id) {
        return SupplierResponse.from(getOrThrow(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        return SupplierResponse.from(supplierRepository.save(mapToEntity(new Supplier(), request)));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier supplier = getOrThrow(id);
        return SupplierResponse.from(supplierRepository.save(mapToEntity(supplier, request)));
    }

    @Transactional
    public void delete(Long id) {
        Supplier supplier = getOrThrow(id);
        supplier.setDeleted(true);
        supplierRepository.save(supplier);
    }

    @Transactional
    public SupplierPriceResponse addPrice(SupplierPriceRequest request) {
        Supplier supplier = getOrThrow(request.supplierId());
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(request.ingredientId())
            .orElseThrow(() -> new ResourceNotFoundException("Ingredient", request.ingredientId()));

        SupplierPrice price = SupplierPrice.builder()
            .supplier(supplier)
            .ingredient(ingredient)
            .pricePerUnit(request.pricePerUnit())
            .effectiveDate(request.effectiveDate())
            .notes(request.notes())
            .build();

        ingredient.setCostPerUnit(request.pricePerUnit());
        ingredientRepository.save(ingredient);

        return SupplierPriceResponse.from(supplierPriceRepository.save(price));
    }

    public List<SupplierPriceResponse> getPriceHistory(Long supplierId) {
        Supplier supplier = getOrThrow(supplierId);
        return supplierPriceRepository.findBySupplierOrderByEffectiveDateDesc(supplier)
            .stream().map(SupplierPriceResponse::from).toList();
    }

    private Supplier getOrThrow(Long id) {
        return supplierRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
    }

    private Supplier mapToEntity(Supplier supplier, SupplierRequest request) {
        supplier.setName(request.name());
        supplier.setContactName(request.contactName());
        supplier.setContactEmail(request.contactEmail());
        supplier.setPhone(request.phone());
        supplier.setAddress(request.address());
        supplier.setWebsite(request.website());
        supplier.setNotes(request.notes());
        return supplier;
    }
}
