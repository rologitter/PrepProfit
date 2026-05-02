package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.BatchIngredientUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BatchIngredientUsageRepository extends JpaRepository<BatchIngredientUsage, Long> {

    List<BatchIngredientUsage> findByBatchId(Long batchId);

    List<BatchIngredientUsage> findByIngredientId(Long ingredientId);
}
