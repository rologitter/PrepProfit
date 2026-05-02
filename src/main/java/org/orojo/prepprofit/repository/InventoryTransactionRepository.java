package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.InventoryTransaction;
import org.orojo.prepprofit.entity.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    Page<InventoryTransaction> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<InventoryTransaction> findByIngredientIdOrderByCreatedAtDesc(Long ingredientId, Pageable pageable);

    List<InventoryTransaction> findByIngredientIdAndType(Long ingredientId, TransactionType type);
}
