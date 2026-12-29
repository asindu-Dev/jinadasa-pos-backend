package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockMovementResponse(Long id, MovementType type, BigDecimal quantityChange, BigDecimal unitCost,
                                    String reason, Long orderId, String username, LocalDateTime createdAt) {
}
