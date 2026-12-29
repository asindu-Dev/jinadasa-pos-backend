package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.*;
import com.asindu.jinadasa_pos.entity.*;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {
    public IngredientResponse toResponse(Ingredient i) {
        return new IngredientResponse(i.getId(), i.getName(), i.getUnitType(), i.getQuantity(), i.getAverageCost(),
                i.getWarningLevel(), i.isActive(), i.isLow());
    }

    public PurchaseResponse toResponse(Purchase p) {
        return new PurchaseResponse(p.getId(), p.getIngredient().getId(), p.getIngredient().getName(),
                p.getIngredient().getUnitType(), p.getQuantity(), p.getTotalPrice(), p.getPurchaseDate(),
                p.getSupplier(), p.getNote(), p.getUser().getUsername());
    }

    public StockMovementResponse toResponse(StockMovement m) {
        return new StockMovementResponse(m.getId(), m.getType(), m.getQuantityChange(), m.getUnitCost(), m.getReason(),
                m.getOrderId(), m.getUser().getUsername(), m.getCreatedAt());
    }

    public CostCorrectionResponse toResponse(CostCorrection c) {
        return new CostCorrectionResponse(c.getId(), c.getOldCost(), c.getNewCost(), c.getReason(),
                c.getUser().getUsername(), c.getCreatedAt());
    }
}
