package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CostCorrectionRequest;
import com.asindu.jinadasa_pos.dto.request.StockAdjustmentRequest;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.entity.CostCorrection;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.entity.Order;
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
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Map<Long, Ingredient> lock(Collection<Long> ingredientIds) {
        if (ingredientIds.isEmpty()) {
            return Map.of();
        }
        return ingredients.findAllForUpdate(ingredientIds).stream()
                .collect(Collectors.toMap(Ingredient::getId, Function.identity()));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void sell(Order order, Map<Long, BigDecimal> needs, Map<Long, Ingredient> locked) {
        needs.forEach((id, quantity) -> {
            Ingredient ingredient = locked.get(id);
            move(ingredient, quantity.negate(), ingredient.getAverageCost(), MovementType.SALE, order.getUser())
                    .setOrderId(order.getId());
        });
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void returnCancelled(Order order, User user) {
        Map<Long, BigDecimal> quantities = new TreeMap<>();
        Map<Long, BigDecimal> costs = new HashMap<>();
        order.getLines().stream().flatMap(l -> l.getIngredients().stream()).forEach(used -> {
            quantities.merge(used.getIngredient().getId(), used.getQuantity(), BigDecimal::add);
            costs.put(used.getIngredient().getId(), used.getUnitCost());
        });
        Map<Long, Ingredient> locked = lock(quantities.keySet());
        quantities.forEach((id, quantity) -> {
            StockMovement movement = move(locked.get(id), quantity, costs.get(id), MovementType.CANCEL, user);
            movement.setOrderId(order.getId());
            movement.setReason(order.getCancelReason());
        });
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
