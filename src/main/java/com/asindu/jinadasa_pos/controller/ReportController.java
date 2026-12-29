package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.response.DishReportResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.RevenueReportResponse;
import com.asindu.jinadasa_pos.enums.ReportPeriod;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@OwnerOnly
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService service;

    @GetMapping("/low-stock")
    List<IngredientResponse> lowStock() {
        return service.lowStock();
    }

    @GetMapping("/revenue")
    RevenueReportResponse revenue(@RequestParam String period, @RequestParam LocalDate date) {
        return service.revenue(ReportPeriod.from(period), date);
    }

    @GetMapping("/by-dish")
    DishReportResponse byDish(@RequestParam String period, @RequestParam LocalDate date) {
        return service.byDish(ReportPeriod.from(period), date);
    }
}
