package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.enums.DiscountType;

import java.math.BigDecimal;
import java.util.List;

/** The order calculations from spec section 5.3. */
public interface PricingService {
    record ExtraPrice(BigDecimal price, int quantityPerPortion) {
    }

    BigDecimal lineAmount(BigDecimal unitPrice, List<ExtraPrice> extras, int quantity);

    /** The discount in rupees. Refuses more than the subtotal. */
    BigDecimal discountAmount(BigDecimal subtotal, DiscountType type, BigDecimal value);

    boolean isAboveLimit(BigDecimal subtotal, BigDecimal discount, BigDecimal limitPercent);

    /** Line amounts after sharing the discount in proportion. The last line takes the rounding difference. */
    List<BigDecimal> netAmounts(List<BigDecimal> lineAmounts, BigDecimal discount);
}
