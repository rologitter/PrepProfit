package org.orojo.prepprofit.dto.response;

import org.orojo.prepprofit.entity.WasteRecord;
import org.orojo.prepprofit.entity.enums.WasteReason;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record WasteResponse(
    Long id,
    Long ingredientId,
    String ingredientName,
    Long batchId,
    BigDecimal quantityWasted,
    String unit,
    WasteReason reason,
    LocalDate wasteDate,
    BigDecimal costLost,
    String notes,
    String recordedByUsername,
    LocalDateTime createdAt
) {
    public static WasteResponse from(WasteRecord w) {
        return new WasteResponse(
            w.getId(),
            w.getIngredient().getId(), w.getIngredient().getName(),
            w.getBatch() != null ? w.getBatch().getId() : null,
            w.getQuantityWasted(), w.getIngredient().getUnit().name(),
            w.getReason(), w.getWasteDate(), w.getCostLost(), w.getNotes(),
            w.getRecordedBy() != null ? w.getRecordedBy().getUsername() : null,
            w.getCreatedAt()
        );
    }
}
