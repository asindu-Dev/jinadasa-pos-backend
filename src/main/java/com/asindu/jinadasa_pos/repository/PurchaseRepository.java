package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.Purchase;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    @EntityGraph(attributePaths = {"ingredient", "user"})
    List<Purchase> findTop200ByOrderByPurchaseDateDescIdDesc();
}
