package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.DiscountType;
import com.asindu.jinadasa_pos.enums.OrderStatus;
import com.asindu.jinadasa_pos.enums.OrderType;
import com.asindu.jinadasa_pos.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Sent to cashiers, so it must never contain costs. */
public record OrderResponse(Long id, Long billNumber, LocalDateTime completedAt, OrderType orderType, OrderStatus status,
                            String cashier, CustomerResponse customer, List<Line> lines, BigDecimal subtotal,
                            DiscountType discountType, BigDecimal discountValue, BigDecimal discountAmount,
                            String discountApprovedBy, BigDecimal total, PaymentMethod paymentMethod,
                            BigDecimal cashReceived, BigDecimal change, LocalDateTime cancelledAt, String cancelledBy,
                            String cancelReason) implements OrderDetails {

    /** unitPrice includes the full portion price. dishAmount leaves out the extras, which have their own amounts. */
    public record Line(Long id, String itemName, String variantName, boolean fullPortion, BigDecimal unitPrice, int quantity,
                       BigDecimal dishAmount, List<LineExtra> extras) {
    }

    /** quantity is for the whole line: portions multiplied by extras per portion. */
    public record LineExtra(String name, BigDecimal unitPrice, int quantity, BigDecimal amount) {
    }
}
