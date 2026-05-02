package org.orojo.prepprofit.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.SaleRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.SaleResponse;
import org.orojo.prepprofit.service.SaleService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @GetMapping
    public ResponseEntity<PageResponse<SaleResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(saleService.findAll(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SaleResponse> record(@Valid @RequestBody SaleRequest request,
                                                @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(saleService.record(request, principal.getUsername()));
    }
}
