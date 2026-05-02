package org.orojo.prepprofit.service;

import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.SaleRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.SaleResponse;
import org.orojo.prepprofit.entity.Recipe;
import org.orojo.prepprofit.entity.Sale;
import org.orojo.prepprofit.entity.User;
import org.orojo.prepprofit.exception.ResourceNotFoundException;
import org.orojo.prepprofit.repository.RecipeRepository;
import org.orojo.prepprofit.repository.SaleRepository;
import org.orojo.prepprofit.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Transactional
    public SaleResponse record(SaleRequest request, String username) {
        Recipe recipe = recipeRepository.findByIdAndDeletedFalse(request.recipeId())
            .orElseThrow(() -> new ResourceNotFoundException("Recipe", request.recipeId()));
        User user = userRepository.findByUsername(username).orElse(null);

        BigDecimal totalRevenue = request.unitPrice().multiply(BigDecimal.valueOf(request.quantitySold()));

        Sale sale = Sale.builder()
            .recipe(recipe).quantitySold(request.quantitySold())
            .saleDate(request.saleDate()).unitPrice(request.unitPrice())
            .totalRevenue(totalRevenue).channel(request.channel())
            .notes(request.notes()).createdBy(user)
            .build();

        return SaleResponse.from(saleRepository.save(sale));
    }

    public PageResponse<SaleResponse> findAll(Pageable pageable) {
        return PageResponse.from(saleRepository.findAllByOrderBySaleDateDesc(pageable).map(SaleResponse::from));
    }

    public SaleResponse findById(Long id) {
        return SaleResponse.from(saleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sale", id)));
    }
}
