package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.enums.DiscountType;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.service.impl.PricingServiceImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingServiceTest {
    private final PricingService pricing = new PricingServiceImpl();

    private static BigDecimal n(String v) {
        return new BigDecimal(v);
    }

    @Test
    void extrasAreChargedForEachPortion() {
        assertThat(pricing.lineAmount(n("900"), List.of(new PricingService.ExtraPrice(n("100"), 1)), 2))
                .isEqualByComparingTo("2000");
    }

    @Test
    void discountsUseRupeesOrPercent() {
        assertThat(pricing.discountAmount(n("1800"), DiscountType.PERCENT, n("10"))).isEqualByComparingTo("180");
        assertThat(pricing.discountAmount(n("333.33"), DiscountType.PERCENT, n("7.5"))).isEqualByComparingTo("25");
        assertThat(pricing.discountAmount(n("1800"), DiscountType.AMOUNT, n("1800"))).isEqualByComparingTo("1800");
    }

    @Test
    void discountAboveTheSubtotalIsRefused() {
        assertThatThrownBy(() -> pricing.discountAmount(n("100"), DiscountType.AMOUNT, n("100.01")))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> pricing.discountAmount(n("100"), DiscountType.PERCENT, n("100.01")))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void limitAppliesToBothDiscountTypes() {
        assertThat(pricing.isAboveLimit(n("1800"), n("180"), n("10"))).isFalse();
        assertThat(pricing.isAboveLimit(n("1800"), n("180.01"), n("10"))).isTrue();
    }

    @Test
    void sharedDiscountAlwaysAddsUpToTheTotal() {
        List<BigDecimal> net = pricing.netAmounts(List.of(n("100"), n("100"), n("100")), n("100"));
        assertThat(net.get(0)).isEqualByComparingTo("66.67");
        assertThat(net.get(2)).isEqualByComparingTo("66.66");
        assertThat(net.stream().reduce(BigDecimal.ZERO, BigDecimal::add)).isEqualByComparingTo("200");
    }
}
