package org.orojo.prepprofit.repository;

import org.orojo.prepprofit.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Page<Supplier> findByDeletedFalse(Pageable pageable);

    Optional<Supplier> findByIdAndDeletedFalse(Long id);

    List<Supplier> findByDeletedFalseAndActiveTrue();
}
