package com.asindu.jinadasa_pos.dto.response;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.math.BigDecimal;

/** The same fields as OrderResponse, plus cost and profit. Sent only to owners. */
public record OrderOwnerResponse(@JsonUnwrapped OrderResponse order, BigDecimal cost, BigDecimal profit,
                                 BigDecimal marginPercent) implements OrderDetails {
}
