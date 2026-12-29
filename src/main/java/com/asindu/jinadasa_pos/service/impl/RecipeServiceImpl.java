package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.RecipeRequest;
import com.asindu.jinadasa_pos.dto.response.RecipeResponse;
import com.asindu.jinadasa_pos.entity.Extra;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.entity.ItemVariant;
import com.asindu.jinadasa_pos.entity.RecipeLine;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.repository.ExtraRepository;
import com.asindu.jinadasa_pos.repository.IngredientRepository;
import com.asindu.jinadasa_pos.repository.ItemVariantRepository;
import com.asindu.jinadasa_pos.repository.RecipeLineRepository;
import com.asindu.jinadasa_pos.service.RecipeService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {
    private final RecipeLineRepository recipes;
    private final ItemVariantRepository variants;
    private final ExtraRepository extras;
    private final IngredientRepository ingredients;

    @Override
    @Transactional(readOnly = true)
    public RecipeResponse getForVariant(Long variantId) {
        return respond(variant(variantId).getPrice(), recipes.findByVariantIdOrderById(variantId));
    }

    @Override
    @Transactional
    public RecipeResponse saveForVariant(Long variantId, RecipeRequest request) {
        ItemVariant variant = variant(variantId);
        recipes.deleteForVariant(variantId);
        return respond(variant.getPrice(), save(variantId, null, request));
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeResponse getForExtra(Long extraId) {
        return respond(extra(extraId).getPrice(), recipes.findByExtraIdOrderById(extraId));
    }

    @Override
    @Transactional
    public RecipeResponse saveForExtra(Long extraId, RecipeRequest request) {
        Extra extra = extra(extraId);
        recipes.deleteForExtra(extraId);
        return respond(extra.getPrice(), save(null, extraId, request));
    }

    private List<RecipeLine> save(Long variantId, Long extraId, RecipeRequest request) {
        Set<Long> used = new HashSet<>();
        List<RecipeLine> lines = new ArrayList<>();
        for (RecipeRequest.Line r : request.lines()) {
            Ingredient ingredient = ingredients.findById(r.ingredientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ingredient"));
            if (!used.add(ingredient.getId())) {
                throw new BusinessRuleException(ingredient.getName() + " is in the recipe twice.");
            }
            if (!ingredient.isActive()) {
                throw new BusinessRuleException(ingredient.getName() + " is inactive and cannot be used.");
            }
            RecipeLine line = new RecipeLine();
            line.setVariantId(variantId);
            line.setExtraId(extraId);
            line.setIngredient(ingredient);
            line.setQuantity(r.quantity());
            lines.add(line);
        }
        return recipes.saveAll(lines);
    }

    private RecipeResponse respond(BigDecimal price, List<RecipeLine> lines) {
        BigDecimal cost = MoneyUtil.money(lines.stream()
                .map(l -> l.getQuantity().multiply(l.getIngredient().getAverageCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return new RecipeResponse(lines.stream().map(l -> new RecipeResponse.Line(l.getIngredient().getId(),
                l.getIngredient().getName(), l.getIngredient().getUnitType(), l.getQuantity(),
                l.getIngredient().getAverageCost())).toList(), price, cost, price.subtract(cost));
    }

    private ItemVariant variant(Long id) {
        return variants.findById(id).orElseThrow(() -> new ResourceNotFoundException("Variant"));
    }

    private Extra extra(Long id) {
        return extras.findById(id).orElseThrow(() -> new ResourceNotFoundException("Extra"));
    }
}
