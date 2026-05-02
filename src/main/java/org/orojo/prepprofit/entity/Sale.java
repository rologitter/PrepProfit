package org.orojo.prepprofit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.orojo.prepprofit.entity.enums.SaleChannel;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales", indexes = {
    @Index(name = "idx_sale_date", columnList = "sale_date"),
    @Index(name = "idx_sale_recipe", columnList = "recipe_id"),
    @Index(name = "idx_sale_channel", columnList = "channel")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sale extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(nullable = false)
    private Integer quantitySold;

    @Column(nullable = false)
    private LocalDate saleDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalRevenue;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SaleChannel channel;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
}
