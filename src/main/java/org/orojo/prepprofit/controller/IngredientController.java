package org.orojo.prepprofit.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.IngredientRequest;
import org.orojo.prepprofit.dto.response.IngredientResponse;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.service.IngredientService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<PageResponse<IngredientResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort) {
        return ResponseEntity.ok(ingredientService.findAll(PageRequest.of(page, size, Sort.by(sort))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IngredientResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ingredientService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MANAGER')")
    public ResponseEntity<IngredientResponse> create(@Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MANAGER')")
    public ResponseEntity<IngredientResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.ok(ingredientService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ingredientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<IngredientResponse>> lowStock() {
        return ResponseEntity.ok(ingredientService.findLowStock());
    }

    @GetMapping("/expiring-soon")
    public ResponseEntity<List<IngredientResponse>> expiringSoon(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(ingredientService.findExpiringSoon(days));
    }
}
