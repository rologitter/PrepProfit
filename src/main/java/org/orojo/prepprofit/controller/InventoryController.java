package org.orojo.prepprofit.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.InventoryTransactionRequest;
import org.orojo.prepprofit.dto.response.InventoryTransactionResponse;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.service.InventoryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/transactions")
    public ResponseEntity<PageResponse<InventoryTransactionResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventoryService.findAll(PageRequest.of(page, size)));
    }

    @GetMapping("/transactions/ingredient/{ingredientId}")
    public ResponseEntity<PageResponse<InventoryTransactionResponse>> findByIngredient(
            @PathVariable Long ingredientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventoryService.findByIngredient(ingredientId, PageRequest.of(page, size)));
    }

    @PostMapping("/transactions")
    public ResponseEntity<InventoryTransactionResponse> record(
            @Valid @RequestBody InventoryTransactionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(inventoryService.recordTransaction(request, principal.getUsername()));
    }
}
