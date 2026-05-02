package org.orojo.prepprofit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
    @NotBlank @Size(max = 100) String name,
    @Size(max = 100) String contactName,
    @Size(max = 100) String contactEmail,
    @Size(max = 20) String phone,
    String address,
    String website,
    String notes
) {}
