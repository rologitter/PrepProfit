package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.Supplier;

import java.time.LocalDateTime;

public record SupplierResponse(
    Long id,
    String name,
    String contactName,
    String contactEmail,
    String phone,
    String address,
    String website,
    String notes,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static SupplierResponse from(Supplier s) {
        return new SupplierResponse(s.getId(), s.getName(), s.getContactName(),
            s.getContactEmail(), s.getPhone(), s.getAddress(), s.getWebsite(),
            s.getNotes(), s.isActive(), s.getCreatedAt(), s.getUpdatedAt());
    }
}
