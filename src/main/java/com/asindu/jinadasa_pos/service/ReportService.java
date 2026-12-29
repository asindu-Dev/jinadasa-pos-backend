package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.response.DishReportResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.RevenueReportResponse;
import com.asindu.jinadasa_pos.enums.ReportPeriod;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    /** Active ingredients at or below their warning level, with those below zero first. */
    List<IngredientResponse> lowStock();

    RevenueReportResponse revenue(ReportPeriod period, LocalDate date);

    DishReportResponse byDish(ReportPeriod period, LocalDate date);
}
