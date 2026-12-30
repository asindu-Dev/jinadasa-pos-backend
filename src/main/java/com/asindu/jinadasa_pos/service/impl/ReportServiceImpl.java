package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.response.DishReportResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.RevenueReportResponse;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.enums.ReportPeriod;
import com.asindu.jinadasa_pos.mapper.ReportMapper;
import com.asindu.jinadasa_pos.mapper.StockMapper;
import com.asindu.jinadasa_pos.repository.IngredientRepository;
import com.asindu.jinadasa_pos.repository.ReportRepository;
import com.asindu.jinadasa_pos.service.ReportService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {
    private final ReportRepository reports;
    private final IngredientRepository ingredients;
    private final ReportMapper mapper;
    private final StockMapper stockMapper;
    private final Clock clock;

    @Override
    public List<IngredientResponse> lowStock() {
        return ingredients.findAllByOrderByName().stream()
                .filter(Ingredient::isActive).filter(Ingredient::isLow)
                .sorted(Comparator.comparing((Ingredient i) -> i.getQuantity().signum() >= 0))
                .map(stockMapper::toResponse).toList();
    }

    @Override
    public RevenueReportResponse revenue(ReportPeriod period, LocalDate date) {
        LocalDate first = period.firstDay(date);
        LocalDate last = period.lastDay(date);
        LocalDateTime from = first.atStartOfDay();
        LocalDateTime to = last.plusDays(1).atStartOfDay();
        List<ReportRepository.DayTotals> totals = reports.days(from, to);
        Map<LocalDate, ReportRepository.DayTotals> byDay = totals.stream()
                .collect(Collectors.toMap(ReportRepository.DayTotals::day, Function.identity()));
        // Days that have not happened yet are not listed.
        LocalDate today = LocalDate.now(clock);
        List<RevenueReportResponse.Day> days = first.datesUntil(last.plusDays(1)).filter(d -> !d.isAfter(today))
                .map(d -> new RevenueReportResponse.Day(d,
                        mapper.toFigures(byDay.containsKey(d) ? List.of(byDay.get(d)) : List.of()))).toList();
        return new RevenueReportResponse(first, last, mapper.toFigures(totals), MoneyUtil.money(reports.wasteCost(from, to)),
                reports.unitsWithoutRecipe(from, to), days);
    }

    @Override
    public DishReportResponse byDish(ReportPeriod period, LocalDate date) {
        LocalDate first = period.firstDay(date);
        LocalDate last = period.lastDay(date);
        LocalDateTime from = first.atStartOfDay();
        LocalDateTime to = last.plusDays(1).atStartOfDay();
        return new DishReportResponse(first, last,
                reports.dishes(from, to).stream().map(mapper::toDish).toList(),
                reports.extras(from, to).stream().map(mapper::toExtra).toList());
    }
}
