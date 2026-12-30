package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Dish figures include their extras. Extra sales are before discount. */
public record DishReportResponse(LocalDate from, LocalDate to, List<Dish> dishes, List<ExtraSales> extras) {
    public record Dish(Long variantId, String itemName, String variantName, boolean fullPortion, long quantity, BigDecimal netRevenue,
                       BigDecimal cost, BigDecimal profit, BigDecimal marginPercent, boolean soldWithoutRecipe) {
    }

    public record ExtraSales(Long extraId, String name, long quantity, BigDecimal sales) {
    }
}
