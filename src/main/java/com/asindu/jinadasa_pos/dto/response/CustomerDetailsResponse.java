package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;

/** Total spent leaves out cancelled orders. */
public record CustomerDetailsResponse(CustomerResponse customer, BigDecimal totalSpent) {
}
