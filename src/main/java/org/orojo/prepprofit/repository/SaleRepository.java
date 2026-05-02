package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    Page<Sale> findAllByOrderBySaleDateDesc(Pageable pageable);

    List<Sale> findBySaleDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT SUM(s.totalRevenue) FROM Sale s WHERE s.saleDate BETWEEN :start AND :end")
    BigDecimal sumRevenueByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT s.recipe.id, s.recipe.name, SUM(s.quantitySold), SUM(s.totalRevenue) FROM Sale s WHERE s.saleDate BETWEEN :start AND :end GROUP BY s.recipe.id, s.recipe.name ORDER BY SUM(s.totalRevenue) DESC")
    List<Object[]> findTopSellingRecipes(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);
}
