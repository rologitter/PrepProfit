package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "batch_ingredient_usages", indexes = {
    @Index(name = "idx_usage_batch", columnList = "batch_id"),
    @Index(name = "idx_usage_ingredient", columnList = "ingredient_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchIngredientUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private ProductionBatch batch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityUsed;

    @Column(precision = 12, scale = 4)
    private BigDecimal costPerUnit;

    @Column(precision = 12, scale = 4)
    private BigDecimal totalCost;
}
