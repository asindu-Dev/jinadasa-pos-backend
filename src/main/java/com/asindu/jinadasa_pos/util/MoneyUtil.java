package com.asindu.jinadasa_pos.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rounding rules from spec section 5. */
public final class MoneyUtil {
    private static final int COST_PLACES = 6;

    private MoneyUtil() {
    }

    public static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** Average cost after a purchase. Without current stock, only the new price counts. */
    public static BigDecimal averageCost(BigDecimal quantity, BigDecimal average, BigDecimal bought, BigDecimal paid) {
        if (quantity.signum() <= 0) {
            return paid.divide(bought, COST_PLACES, RoundingMode.HALF_UP);
        }
        return quantity.multiply(average).add(paid).divide(quantity.add(bought), COST_PLACES, RoundingMode.HALF_UP);
    }
}
