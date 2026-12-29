package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.enums.DiscountType;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.service.PricingService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class PricingServiceImpl implements PricingService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public BigDecimal lineAmount(BigDecimal unitPrice, List<ExtraPrice> extras, int quantity) {
        BigDecimal portion = extras.stream()
                .map(e -> e.price().multiply(BigDecimal.valueOf(e.quantityPerPortion())))
                .reduce(unitPrice, BigDecimal::add);
        return MoneyUtil.money(portion.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public BigDecimal discountAmount(BigDecimal subtotal, DiscountType type, BigDecimal value) {
        BigDecimal amount = type == DiscountType.PERCENT ? percentOf(subtotal, value) : MoneyUtil.money(value);
        if (amount.compareTo(subtotal) > 0 || (type == DiscountType.PERCENT && value.compareTo(HUNDRED) > 0)) {
            throw new BusinessRuleException("The discount cannot be more than the subtotal.");
        }
        return amount;
    }

    @Override
    public boolean isAboveLimit(BigDecimal subtotal, BigDecimal discount, BigDecimal limitPercent) {
        return discount.compareTo(percentOf(subtotal, limitPercent)) > 0;
    }

    @Override
    public List<BigDecimal> netAmounts(List<BigDecimal> lineAmounts, BigDecimal discount) {
        BigDecimal subtotal = lineAmounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal left = discount;
        List<BigDecimal> result = new ArrayList<>();
        for (int i = 0; i < lineAmounts.size(); i++) {
            BigDecimal amount = lineAmounts.get(i);
            BigDecimal share = i == lineAmounts.size() - 1 ? left
                    : discount.multiply(amount).divide(subtotal, 2, RoundingMode.HALF_UP);
            left = left.subtract(share);
            result.add(amount.subtract(share));
        }
        return result;
    }

    private BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
