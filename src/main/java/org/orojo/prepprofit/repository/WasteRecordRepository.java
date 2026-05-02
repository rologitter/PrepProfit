package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.WasteRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface WasteRecordRepository extends JpaRepository<WasteRecord, Long> {

    Page<WasteRecord> findAllByOrderByWasteDateDesc(Pageable pageable);

    List<WasteRecord> findByWasteDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT SUM(w.costLost) FROM WasteRecord w WHERE w.wasteDate BETWEEN :start AND :end")
    BigDecimal sumCostLostByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT w.ingredient.id, w.ingredient.name, SUM(w.quantityWasted), SUM(w.costLost) FROM WasteRecord w WHERE w.wasteDate BETWEEN :start AND :end GROUP BY w.ingredient.id, w.ingredient.name ORDER BY SUM(w.costLost) DESC")
    List<Object[]> findWasteSummaryByIngredient(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
