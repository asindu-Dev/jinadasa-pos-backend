package com.asindu.jinadasa_pos.exception;

import java.math.BigDecimal;

public class DiscountLimitExceededException extends BusinessRuleException {
    public DiscountLimitExceededException(BigDecimal limit) {
        super("DISCOUNT_LIMIT_EXCEEDED", "This discount is above the "
                + limit.stripTrailingZeros().toPlainString() + "% limit. Owner approval is required.");
    }
}
