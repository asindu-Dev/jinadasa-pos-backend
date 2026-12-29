package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.StockMovement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    @EntityGraph(attributePaths = "user")
    List<StockMovement> findTop200ByIngredientIdOrderByIdDesc(Long ingredientId);

    boolean existsByIngredientId(Long ingredientId);
}
