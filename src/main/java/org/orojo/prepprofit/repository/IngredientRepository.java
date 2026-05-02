package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    Page<Ingredient> findByDeletedFalse(Pageable pageable);

    Optional<Ingredient> findByIdAndDeletedFalse(Long id);

    @Query("SELECT i FROM Ingredient i WHERE i.currentStock <= i.minimumStock AND i.deleted = false AND i.active = true")
    List<Ingredient> findLowStockIngredients();

    @Query("SELECT i FROM Ingredient i WHERE i.expirationDate IS NOT NULL AND i.expirationDate <= :date AND i.deleted = false AND i.active = true")
    List<Ingredient> findExpiringBefore(@Param("date") LocalDate date);

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);
}
