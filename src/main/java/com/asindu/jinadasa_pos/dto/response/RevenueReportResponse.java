package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Gross profit does not deduct gas, salaries, rent or waste. */
public record RevenueReportResponse(LocalDate from, LocalDate to, Figures total, BigDecimal wasteCost,
                                    long unitsWithoutRecipe, List<Day> days) {

    public record Figures(long orders, BigDecimal grossSales, BigDecimal discounts, BigDecimal netRevenue,
                          BigDecimal cost, BigDecimal profit, BigDecimal marginPercent) {
    }

    public record Day(LocalDate date, Figures figures) {
    }
}
