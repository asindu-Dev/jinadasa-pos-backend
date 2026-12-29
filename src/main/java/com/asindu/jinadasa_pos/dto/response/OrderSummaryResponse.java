package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.OrderStatus;
import com.asindu.jinadasa_pos.enums.OrderType;
import com.asindu.jinadasa_pos.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryResponse(Long id, Long billNumber, LocalDateTime completedAt, OrderType orderType,
                                   OrderStatus status, String customerName, BigDecimal total,
                                   PaymentMethod paymentMethod, String cashier) {
}
