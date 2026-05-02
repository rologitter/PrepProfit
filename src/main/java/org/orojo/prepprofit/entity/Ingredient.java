package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.orojo.prepprofit.entity.enums.IngredientCategory;
import org.orojo.prepprofit.entity.enums.UnitOfMeasure;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ingredients", indexes = {
    @Index(name = "idx_ingredient_name", columnList = "name"),
    @Index(name = "idx_ingredient_supplier", columnList = "supplier_id"),
    @Index(name = "idx_ingredient_expiration", columnList = "expiration_date"),
    @Index(name = "idx_ingredient_category", columnList = "category")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UnitOfMeasure unit;

    @Column(precision = 12, scale = 3)
    @Builder.Default
    private BigDecimal currentStock = BigDecimal.ZERO;

    @Column(precision = 12, scale = 3)
    @Builder.Default
    private BigDecimal minimumStock = BigDecimal.ZERO;

    @Column(precision = 12, scale = 4)
    private BigDecimal costPerUnit;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IngredientCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private LocalDate expirationDate;

    private String sku;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private boolean deleted = false;
}
