package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.orojo.prepprofit.entity.enums.WasteReason;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "waste_records", indexes = {
    @Index(name = "idx_waste_date", columnList = "waste_date"),
    @Index(name = "idx_waste_ingredient", columnList = "ingredient_id"),
    @Index(name = "idx_waste_batch", columnList = "batch_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WasteRecord extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private ProductionBatch batch;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityWasted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WasteReason reason;

    @Column(nullable = false)
    private LocalDate wasteDate;

    @Column(precision = 12, scale = 4)
    private BigDecimal costLost;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;
}
