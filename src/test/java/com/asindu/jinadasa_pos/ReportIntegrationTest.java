package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReportIntegrationTest extends MenuFixture {
    // Wednesday 11 November 2026. Its week runs from Monday 9 to Sunday 15.
    private void sellAt(String time, String lines, String total, String more) throws Exception {
        long id = createId("/api/orders", ownerToken, order(lines, total, more));
        jdbc.update("update orders set completed_at = ? where id = ?", LocalDateTime.parse(time), id);
    }

    private String report(String name, String period) {
        return "/api/reports/" + name + "?period=" + period + "&date=2026-11-11";
    }

    @Test
    void check10_periodsAndDishesAddUp() throws Exception {
        String extra = "{\"extraId\":%d,\"quantityPerPortion\":1}".formatted(extraEgg);
        sellAt("2026-11-01T10:00:00", line(chickenKottu, 1, ""), "900", "");
        sellAt("2026-11-08T23:59:59.999", line(chickenKottu, 1, ""), "900", "");
        sellAt("2026-11-09T00:00:00", line(chickenKottu, 1, ""), "900", "");
        sellAt("2026-11-11T12:00:00", line(chickenKottu, 2, ""), "1620", TEN_PERCENT);
        sellAt("2026-11-11T13:00:00", line(chickenKottu, 1, extra) + "," + line(plainKottu, 3, ""), "2400",
                ",\"discount\":{\"type\":\"AMOUNT\",\"value\":100}");
        sellAt("2026-11-15T23:59:59", line(plainKottu, 1, ""), "500", "");
        sellAt("2026-11-16T00:00:00", line(plainKottu, 1, ""), "500", "");

        get(report("revenue", "daily"), ownerToken).andExpect(status().isOk())
                .andExpect(jsonPath("$.total.orders").value(2))
                .andExpect(jsonPath("$.total.grossSales").value(4300.0))
                .andExpect(jsonPath("$.total.discounts").value(280.0))
                .andExpect(jsonPath("$.total.netRevenue").value(4020.0))
                // 3 chicken kottu at 260 and one egg at 45. Plain kottu has no recipe.
                .andExpect(jsonPath("$.total.cost").value(825.0))
                .andExpect(jsonPath("$.total.profit").value(3195.0))
                .andExpect(jsonPath("$.total.marginPercent").value(79.5))
                .andExpect(jsonPath("$.unitsWithoutRecipe").value(3));
        get(report("revenue", "weekly"), ownerToken)
                .andExpect(jsonPath("$.from").value("2026-11-09")).andExpect(jsonPath("$.to").value("2026-11-15"))
                .andExpect(jsonPath("$.days", hasSize(7)))
                .andExpect(jsonPath("$.days[*].figures.netRevenue", contains(900.0, 0, 4020.0, 0, 0, 0, 500.0)))
                .andExpect(jsonPath("$.days[1].figures.marginPercent").isEmpty())
                .andExpect(jsonPath("$.total.netRevenue").value(5420.0));
        get(report("revenue", "monthly"), ownerToken).andExpect(jsonPath("$.days", hasSize(30)))
                .andExpect(jsonPath("$.total.netRevenue").value(7720.0));

        // Rs. 100 shared over 1000 and 1500 gives 40 and 60.
        get(report("by-dish", "daily"), ownerToken).andExpect(jsonPath("$.dishes", hasSize(2)))
                .andExpect(jsonPath("$.dishes[0].variantName").value("Chicken")).andExpect(jsonPath("$.dishes[0].quantity").value(3))
                .andExpect(jsonPath("$.dishes[0].netRevenue").value(2580.0)).andExpect(jsonPath("$.dishes[0].cost").value(825.0))
                .andExpect(jsonPath("$.dishes[1].netRevenue").value(1440.0)).andExpect(jsonPath("$.dishes[1].soldWithoutRecipe").value(true))
                .andExpect(jsonPath("$.extras[0].quantity").value(1)).andExpect(jsonPath("$.extras[0].sales").value(100.0));
    }

    @Test
    void check7_cancelledOrdersLeaveTheReports() throws Exception {
        long id = createId("/api/orders", ownerToken, order(line(chickenKottu, 1, ""), "900", ""));
        String url = "/api/reports/revenue?period=daily&date=" + today;
        get(url, ownerToken).andExpect(jsonPath("$.total.netRevenue").value(900.0));
        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\"Test\"}");
        get(url, ownerToken).andExpect(jsonPath("$.total.orders").value(0)).andExpect(jsonPath("$.total.marginPercent").isEmpty());
        get("/api/reports/by-dish?period=daily&date=" + today, ownerToken).andExpect(jsonPath("$.dishes", hasSize(0)));
    }

    @Test
    void check9_lowStockListsNegativeFirst() throws Exception {
        jdbc.update("update ingredients set quantity = 10 where id = ?", chicken);
        jdbc.update("update ingredients set quantity = -1 where id = ?", rotti);
        jdbc.update("update ingredients set quantity = 10.001 where id = ?", egg);
        get("/api/reports/low-stock", ownerToken).andExpect(jsonPath("$[*].name", contains("Rotti", "Chicken")));
    }

    @Test
    void wasteIsShownSeparately() throws Exception {
        post("/api/stock-adjustments", ownerToken, "{\"ingredientId\":%d,\"type\":\"WASTE\",\"quantity\":500,\"reason\":\"Spoiled\"}".formatted(chicken));
        get("/api/reports/revenue?period=daily&date=" + today, ownerToken)
                .andExpect(jsonPath("$.wasteCost").value(600.0)).andExpect(jsonPath("$.total.profit").value(0));
    }

    @Test
    void reportsAreForTheOwnerAndNeedAValidPeriod() throws Exception {
        for (String name : new String[]{"low-stock", "revenue?period=daily&date=2026-11-11", "by-dish?period=daily&date=2026-11-11"}) {
            get("/api/reports/" + name, cashierToken).andExpect(status().isForbidden());
        }
        get(report("revenue", "yearly"), ownerToken).andExpect(status().isUnprocessableContent());
        get("/api/reports/revenue?period=daily&date=today", ownerToken).andExpect(status().isBadRequest());
    }
}
