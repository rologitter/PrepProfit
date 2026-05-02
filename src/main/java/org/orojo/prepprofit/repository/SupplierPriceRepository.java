package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.Ingredient;
import org.orojo.prepprofit.entity.Supplier;
import org.orojo.prepprofit.entity.SupplierPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierPriceRepository extends JpaRepository<SupplierPrice, Long> {

    List<SupplierPrice> findBySupplierOrderByEffectiveDateDesc(Supplier supplier);

    List<SupplierPrice> findByIngredientOrderByEffectiveDateDesc(Ingredient ingredient);

    Optional<SupplierPrice> findTopBySupplierAndIngredientOrderByEffectiveDateDesc(Supplier supplier, Ingredient ingredient);
}
