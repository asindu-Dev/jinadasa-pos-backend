package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CostCorrectionRequest;
import com.asindu.jinadasa_pos.dto.request.StockAdjustmentRequest;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.entity.Purchase;
import com.asindu.jinadasa_pos.security.AuthUser;

/** The only place that changes ingredient quantities. Every change writes a stock movement. */
public interface StockService {
    IngredientResponse adjust(StockAdjustmentRequest request, AuthUser user);

    IngredientResponse correctCost(Long ingredientId, CostCorrectionRequest request, AuthUser user);

    /** Adds a saved purchase to stock. Its ingredient must already be locked by this transaction. */
    void addPurchase(Purchase purchase);
}
