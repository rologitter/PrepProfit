package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_batches", indexes = {
    @Index(name = "idx_batch_date", columnList = "batch_date"),
    @Index(name = "idx_batch_recipe", columnList = "recipe_id"),
    @Index(name = "idx_batch_created_by", columnList = "created_by")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionBatch extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(nullable = false)
    private LocalDate batchDate;

    @Column(nullable = false)
    private Integer quantityProduced;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(precision = 12, scale = 4)
    private BigDecimal totalCost;

    @Column(precision = 12, scale = 4)
    private BigDecimal costPerUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BatchIngredientUsage> usages = new ArrayList<>();
}
