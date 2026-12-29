package com.asindu.jinadasa_pos.repository;

import com.asindu.jinadasa_pos.entity.RecipeLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface RecipeLineRepository extends JpaRepository<RecipeLine, Long> {
    List<RecipeLine> findByVariantIdOrderById(Long variantId);

    List<RecipeLine> findByExtraIdOrderById(Long extraId);

    List<RecipeLine> findByVariantIdIn(Collection<Long> variantIds);

    List<RecipeLine> findByExtraIdIn(Collection<Long> extraIds);

    boolean existsByIngredientId(Long ingredientId);

    @Query("select distinct r.variantId from RecipeLine r where r.variantId is not null")
    Set<Long> findVariantIdsWithRecipe();

    @Query("select distinct r.extraId from RecipeLine r where r.extraId is not null")
    Set<Long> findExtraIdsWithRecipe();

    @Modifying
    @Query("delete from RecipeLine r where r.variantId = :variantId")
    void deleteForVariant(Long variantId);

    @Modifying
    @Query("delete from RecipeLine r where r.extraId = :extraId")
    void deleteForExtra(Long extraId);
}
