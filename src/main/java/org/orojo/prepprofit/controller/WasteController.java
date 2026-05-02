package org.orojo.prepprofit.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orojo.prepprofit.dto.request.WasteRequest;
import org.orojo.prepprofit.dto.response.PageResponse;
import org.orojo.prepprofit.dto.response.WasteResponse;
import org.orojo.prepprofit.service.WasteService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/waste")
@RequiredArgsConstructor
public class WasteController {

    private final WasteService wasteService;

    @GetMapping
    public ResponseEntity<PageResponse<WasteResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wasteService.findAll(PageRequest.of(page, size)));
    }

    @PostMapping
    public ResponseEntity<WasteResponse> record(@Valid @RequestBody WasteRequest request,
                                                 @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(wasteService.record(request, principal.getUsername()));
    }
}
