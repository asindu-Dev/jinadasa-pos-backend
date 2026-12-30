package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.OrderDetails;
import com.asindu.jinadasa_pos.dto.response.OrderOwnerResponse;
import com.asindu.jinadasa_pos.dto.response.OrderResponse;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.entity.Order;
import com.asindu.jinadasa_pos.entity.OrderLine;
import com.asindu.jinadasa_pos.entity.OrderLineExtra;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final CustomerMapper customers;

    public OrderSummaryResponse toSummary(Order o) {
        return new OrderSummaryResponse(o.getId(), o.getBillNumber(), o.getCompletedAt(), o.getOrderType(), o.getStatus(),
                o.getCustomer() == null ? null : o.getCustomer().getName(), o.getTotal(), o.getPaymentMethod(),
                o.getUser().getUsername());
    }

    public OrderDetails toDetails(Order o, boolean forOwner) {
        OrderResponse order = new OrderResponse(o.getId(), o.getBillNumber(), o.getCompletedAt(), o.getOrderType(),
                o.getStatus(), o.getUser().getUsername(),
                o.getCustomer() == null ? null : customers.toResponse(o.getCustomer()),
                o.getLines().stream().map(this::toLine).toList(), o.getSubtotal(), o.getDiscountType(),
                o.getDiscountValue(), o.getDiscountAmount(), name(o.getDiscountApprovedBy()), o.getTotal(),
                o.getPaymentMethod(), o.getCashReceived(), o.getChangeAmount(), o.getCancelledAt(),
                name(o.getCancelledBy()), o.getCancelReason());
        if (!forOwner) {
            return order;
        }
        BigDecimal profit = o.getTotal().subtract(o.getCost());
        return new OrderOwnerResponse(order, o.getCost(), profit, MoneyUtil.marginPercent(profit, o.getTotal()));
    }

    private OrderResponse.Line toLine(OrderLine l) {
        return new OrderResponse.Line(l.getId(), l.getItemName(), l.getVariantName(), l.isFullPortion(), l.getUnitPrice(),
                l.getQuantity(),
                l.getUnitPrice().multiply(BigDecimal.valueOf(l.getQuantity())),
                l.getExtras().stream().map(e -> toExtra(e, l.getQuantity())).toList());
    }

    private OrderResponse.LineExtra toExtra(OrderLineExtra e, int portions) {
        int quantity = portions * e.getQuantityPerPortion();
        return new OrderResponse.LineExtra(e.getExtraName(), e.getUnitPrice(), quantity,
                e.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
    }

    private String name(User user) {
        return user == null ? null : user.getUsername();
    }
}
