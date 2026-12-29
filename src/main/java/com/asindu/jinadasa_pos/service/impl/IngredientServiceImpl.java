package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.IngredientRequest;
import com.asindu.jinadasa_pos.dto.response.CostCorrectionResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.StockMovementResponse;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.StockMapper;
import com.asindu.jinadasa_pos.repository.CostCorrectionRepository;
import com.asindu.jinadasa_pos.repository.IngredientRepository;
import com.asindu.jinadasa_pos.repository.RecipeLineRepository;
import com.asindu.jinadasa_pos.repository.StockMovementRepository;
import com.asindu.jinadasa_pos.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {
    private final IngredientRepository ingredients;
    private final RecipeLineRepository recipes;
    private final StockMovementRepository movements;
    private final CostCorrectionRepository corrections;
    private final StockMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<IngredientResponse> list() {
        return ingredients.findAllByOrderByName().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public IngredientResponse get(Long id) {
        return mapper.toResponse(ingredients.findById(id).orElseThrow(this::notFound));
    }

    @Override
    @Transactional
    public IngredientResponse create(IngredientRequest request) {
        return save(new Ingredient(), request);
    }

    @Override
    @Transactional
    public IngredientResponse update(Long id, IngredientRequest request) {
        // Locked, because saving writes the whole row and must not undo a sale made at the same time.
        Ingredient ingredient = ingredients.findByIdForUpdate(id).orElseThrow(this::notFound);
        boolean inRecipe = recipes.existsByIngredientId(id);
        if (ingredient.getUnitType() != request.unitType() && (inRecipe || movements.existsByIngredientId(id))) {
            throw new BusinessRuleException("The unit cannot change after the ingredient has been used.");
        }
        if (!request.active() && inRecipe) {
            throw new BusinessRuleException("This ingredient is used in a recipe. Remove it from its recipes first.");
        }
        return save(ingredient, request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovementResponse> movements(Long id) {
        return movements.findTop200ByIngredientIdOrderByIdDesc(id).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CostCorrectionResponse> costCorrections(Long id) {
        return corrections.findByIngredientIdOrderByIdDesc(id).stream().map(mapper::toResponse).toList();
    }

    private IngredientResponse save(Ingredient ingredient, IngredientRequest request) {
        String name = request.name().trim();
        if (ingredients.findByName(name).filter(other -> other != ingredient).isPresent()) {
            throw new DuplicateResourceException("An ingredient with this name already exists.");
        }
        ingredient.setName(name);
        ingredient.setUnitType(request.unitType());
        ingredient.setWarningLevel(request.warningLevel());
        ingredient.setActive(request.active());
        return mapper.toResponse(ingredients.save(ingredient));
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("Ingredient");
    }
}
