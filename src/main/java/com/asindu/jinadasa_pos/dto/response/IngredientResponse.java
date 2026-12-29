package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.UnitType;

import java.math.BigDecimal;

public record IngredientResponse(Long id, String name, UnitType unitType, BigDecimal quantity, BigDecimal averageCost,
                                 BigDecimal warningLevel, boolean active, boolean low) {
}
