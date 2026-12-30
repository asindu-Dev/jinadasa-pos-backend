package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.CostCorrection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CostCorrectionRepository extends JpaRepository<CostCorrection, Long> {
    @EntityGraph(attributePaths = "user")
    List<CostCorrection> findByIngredientIdOrderByIdDesc(Long ingredientId);
}
