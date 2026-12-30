package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.DishReportResponse;
import com.asindu.jinadasa_pos.dto.response.RevenueReportResponse;
import com.asindu.jinadasa_pos.repository.ReportRepository;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

@Component
public class ReportMapper {
    public RevenueReportResponse.Figures toFigures(List<ReportRepository.DayTotals> days) {
        BigDecimal revenue = sum(days, ReportRepository.DayTotals::netRevenue);
        BigDecimal cost = sum(days, ReportRepository.DayTotals::cost);
        BigDecimal profit = revenue.subtract(cost);
        return new RevenueReportResponse.Figures(days.stream().mapToLong(ReportRepository.DayTotals::orders).sum(),
                sum(days, ReportRepository.DayTotals::grossSales), sum(days, ReportRepository.DayTotals::discounts),
                revenue, cost, profit, MoneyUtil.marginPercent(profit, revenue));
    }

    public DishReportResponse.Dish toDish(ReportRepository.DishTotals d) {
        BigDecimal profit = d.netRevenue().subtract(d.cost());
        return new DishReportResponse.Dish(d.variantId(), d.itemName(), d.variantName(), d.fullPortion(), d.quantity(), d.netRevenue(),
                d.cost(), profit, MoneyUtil.marginPercent(profit, d.netRevenue()), d.soldWithoutRecipe());
    }

    public DishReportResponse.ExtraSales toExtra(ReportRepository.ExtraTotals e) {
        return new DishReportResponse.ExtraSales(e.extraId(), e.name(), e.quantity(), e.sales());
    }

    private BigDecimal sum(List<ReportRepository.DayTotals> days, Function<ReportRepository.DayTotals, BigDecimal> value) {
        return days.stream().map(value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
