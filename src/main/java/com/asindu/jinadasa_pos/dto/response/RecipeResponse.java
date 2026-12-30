package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.UnitType;

import java.math.BigDecimal;
import java.util.List;

public record RecipeResponse(List<Line> lines, BigDecimal price, BigDecimal cost, BigDecimal profit) {
    public record Line(Long ingredientId, String ingredientName, UnitType unitType, BigDecimal quantity,
                       BigDecimal averageCost) {
    }
}
