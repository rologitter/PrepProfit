package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.ProductionBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ProductionBatchRepository extends JpaRepository<ProductionBatch, Long> {

    Page<ProductionBatch> findAllByOrderByBatchDateDesc(Pageable pageable);

    List<ProductionBatch> findByBatchDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT SUM(b.totalCost) FROM ProductionBatch b WHERE b.batchDate BETWEEN :start AND :end")
    BigDecimal sumTotalCostByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COUNT(b) FROM ProductionBatch b WHERE b.batchDate = :date")
    long countByBatchDate(@Param("date") LocalDate date);
}
