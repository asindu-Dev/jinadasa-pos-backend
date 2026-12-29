package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CostCorrectionRequest;
import com.asindu.jinadasa_pos.dto.request.StockAdjustmentRequest;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.entity.Order;
import com.asindu.jinadasa_pos.entity.Purchase;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.security.AuthUser;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

/** The only place that changes ingredient quantities. Every change writes a stock movement. */
public interface StockService {
    IngredientResponse adjust(StockAdjustmentRequest request, AuthUser user);

    IngredientResponse correctCost(Long ingredientId, CostCorrectionRequest request, AuthUser user);

    /** Adds a saved purchase to stock. Its ingredient must already be locked by this transaction. */
    void addPurchase(Purchase purchase);

    /** Locks ingredients in ID order and returns them by ID. */
    Map<Long, Ingredient> lock(Collection<Long> ingredientIds);

    /** Removes what a new order used. The ingredients must come from {@link #lock}. */
    void sell(Order order, Map<Long, BigDecimal> needs, Map<Long, Ingredient> locked);

    /** Puts back exactly what a cancelled order used. */
    void returnCancelled(Order order, User user);
}
