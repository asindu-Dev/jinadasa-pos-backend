package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.UnitType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseResponse(Long id, Long ingredientId, String ingredientName, UnitType unitType,
                               BigDecimal quantity, BigDecimal totalPrice, LocalDate purchaseDate, String supplier,
                               String note, String username) {
}
