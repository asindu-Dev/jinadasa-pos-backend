package com.asindu.jinadasa_pos.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyUtilTest {
    private static BigDecimal n(String v) {
        return new BigDecimal(v);
    }

    @Test
    void averageCostMatchesTheSpecExample() {
        assertThat(MoneyUtil.averageCost(n("5000"), n("1.10"), n("10000"), n("12000"))).isEqualByComparingTo("1.166667");
    }

    @Test
    void withoutStockOnlyTheNewPriceCounts() {
        assertThat(MoneyUtil.averageCost(n("0"), n("9"), n("100"), n("250"))).isEqualByComparingTo("2.5");
        assertThat(MoneyUtil.averageCost(n("-40"), n("9"), n("100"), n("250"))).isEqualByComparingTo("2.5");
    }

    @Test
    void moneyRoundsHalfUp() {
        assertThat(MoneyUtil.money(n("10.005"))).isEqualByComparingTo("10.01");
    }
}
