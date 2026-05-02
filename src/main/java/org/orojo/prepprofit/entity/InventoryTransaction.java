package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.orojo.prepprofit.entity.enums.TransactionType;

import java.math.BigDecimal;

@Entity
@Table(name = "inventory_transactions", indexes = {
    @Index(name = "idx_inv_tx_ingredient", columnList = "ingredient_id"),
    @Index(name = "idx_inv_tx_type", columnList = "type"),
    @Index(name = "idx_inv_tx_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryTransaction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(precision = 12, scale = 4)
    private BigDecimal unitCost;

    @Column(precision = 12, scale = 4)
    private BigDecimal totalCost;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private Long referenceId;

    @Column(length = 50)
    private String referenceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
}
