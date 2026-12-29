package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CostCorrectionRequest;
import com.asindu.jinadasa_pos.dto.request.StockAdjustmentRequest;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.entity.CostCorrection;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.entity.Purchase;
import com.asindu.jinadasa_pos.entity.StockMovement;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.enums.AdjustmentType;
import com.asindu.jinadasa_pos.enums.MovementType;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.StockMapper;
import com.asindu.jinadasa_pos.repository.CostCorrectionRepository;
import com.asindu.jinadasa_pos.repository.IngredientRepository;
import com.asindu.jinadasa_pos.repository.StockMovementRepository;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.service.StockService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {
    private final IngredientRepository ingredients;
    private final StockMovementRepository movements;
    private final CostCorrectionRepository corrections;
    private final UserRepository users;
    private final StockMapper mapper;
    private final Clock clock;

    @Override
    @Transactional
    public IngredientResponse adjust(StockAdjustmentRequest request, AuthUser user) {
        Ingredient ingredient = lock(request.ingredientId());
        boolean waste = request.type() == AdjustmentType.WASTE;
        if (waste && request.quantity().signum() == 0) {
            throw new BusinessRuleException("Enter how much was wasted.");
        }
        BigDecimal change = waste ? request.quantity().negate() : request.quantity().subtract(ingredient.getQuantity());
        move(ingredient, change, ingredient.getAverageCost(), waste ? MovementType.WASTE : MovementType.COUNT,
                users.getReferenceById(user.id())).setReason(request.reason().trim());
        return mapper.toResponse(ingredient);
    }

    @Override
    @Transactional
    public IngredientResponse correctCost(Long ingredientId, CostCorrectionRequest request, AuthUser user) {
        Ingredient ingredient = lock(ingredientId);
        CostCorrection correction = new CostCorrection();
        correction.setIngredient(ingredient);
        correction.setOldCost(ingredient.getAverageCost());
        correction.setNewCost(request.newCost());
        correction.setReason(request.reason().trim());
        correction.setUser(users.getReferenceById(user.id()));
        correction.setCreatedAt(LocalDateTime.now(clock));
        corrections.save(correction);
        ingredient.setAverageCost(request.newCost());
        return mapper.toResponse(ingredient);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void addPurchase(Purchase purchase) {
        Ingredient ingredient = purchase.getIngredient();
        ingredient.setAverageCost(MoneyUtil.averageCost(ingredient.getQuantity(), ingredient.getAverageCost(),
                purchase.getQuantity(), purchase.getTotalPrice()));
        BigDecimal unitCost = purchase.getTotalPrice().divide(purchase.getQuantity(), 6, RoundingMode.HALF_UP);
        StockMovement movement = move(ingredient, purchase.getQuantity(), unitCost, MovementType.PURCHASE, purchase.getUser());
        movement.setPurchaseId(purchase.getId());
        movement.setReason(purchase.getNote());
    }

    private StockMovement move(Ingredient ingredient, BigDecimal change, BigDecimal unitCost, MovementType type, User user) {
        ingredient.setQuantity(ingredient.getQuantity().add(change));
        StockMovement movement = new StockMovement();
        movement.setIngredient(ingredient);
        movement.setQuantityChange(change);
        movement.setUnitCost(unitCost);
        movement.setType(type);
        movement.setUser(user);
        movement.setCreatedAt(LocalDateTime.now(clock));
        return movements.save(movement);
    }

    private Ingredient lock(Long id) {
        return ingredients.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Ingredient"));
    }
}
