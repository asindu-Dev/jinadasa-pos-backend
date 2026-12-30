package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FullPortionIntegrationTest extends MenuFixture {
    private String settings(String price, String percent) {
        return """
                {"hotelName":"Jinadasa Hotel","address":"","phone":"","footerMessage":"","openingHours":"","cashierDiscountLimit":10,
                "fullPortionPrice":%s,"fullPortionRecipePercent":%s}""".formatted(price, percent);
    }

    @Test
    void fullPortionCostsMoreAndUsesMoreStock() throws Exception {
        String egg = "{\"extraId\":%d,\"quantityPerPortion\":1}".formatted(extraEgg);
        // 2 x (900 + 200 + 100). Uses 2 x 150 g x 1.5 chicken, 2 x 2 x 1.5 rotti and 2 eggs.
        long id = createId("/api/orders", cashierToken, order(fullLine(chickenKottu, 2, egg), "2400", ""));
        assertThat(stockOf(chicken)).isEqualByComparingTo("9550");
        assertThat(stockOf(rotti)).isEqualByComparingTo("94");
        assertThat(stockOf(this.egg)).isEqualByComparingTo("28");
        get("/api/orders/" + id, ownerToken).andExpect(jsonPath("$.lines[0].fullPortion").value(true))
                .andExpect(jsonPath("$.lines[0].unitPrice").value(1100.0))
                // 450 g x 1.20 + 6 x 40 + 2 x 45
                .andExpect(jsonPath("$.cost").value(870.0));

        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\"Test\"}").andExpect(status().isOk());
        assertThat(stockOf(chicken)).isEqualByComparingTo("10000");
        assertThat(stockOf(rotti)).isEqualByComparingTo("100");
    }

    @Test
    void reportShowsNormalAndFullSeparately() throws Exception {
        createId("/api/orders", ownerToken, order(line(chickenKottu, 1, "") + "," + fullLine(chickenKottu, 1, ""), "2000", ""));
        get("/api/reports/by-dish?period=daily&date=" + today, ownerToken).andExpect(jsonPath("$.dishes", hasSize(2)))
                .andExpect(jsonPath("$.dishes[0].fullPortion").value(true)).andExpect(jsonPath("$.dishes[0].netRevenue").value(1100.0))
                .andExpect(jsonPath("$.dishes[1].fullPortion").value(false)).andExpect(jsonPath("$.dishes[1].netRevenue").value(900.0));
    }

    @Test
    void ownerChangesThePriceAndOldOrdersKeepTheirs() throws Exception {
        long id = createId("/api/orders", cashierToken, order(fullLine(chickenKottu, 1, ""), "1100", ""));
        put("/api/settings", ownerToken, settings("250", "200")).andExpect(status().isOk())
                .andExpect(jsonPath("$.fullPortionPrice").value(250));
        post("/api/orders", cashierToken, order(fullLine(chickenKottu, 1, ""), "1100", ""))
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("PRICE_CHANGED"));
        createId("/api/orders", cashierToken, order(fullLine(chickenKottu, 1, ""), "1150", ""));
        get("/api/orders/" + id, cashierToken).andExpect(jsonPath("$.lines[0].unitPrice").value(1100.0));
        put("/api/settings", ownerToken, settings("-1", "50")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullPortionPrice").exists())
                .andExpect(jsonPath("$.fieldErrors.fullPortionRecipePercent").exists());
    }

    @Test
    void onlyChosenDishesHaveAFullPortion() throws Exception {
        jdbc.update("update items set full_portion = 0");
        post("/api/orders", cashierToken, order(fullLine(chickenKottu, 1, ""), "1100", ""))
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("ITEM_UNAVAILABLE"));
        post("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", "")).andExpect(status().isCreated());
    }
}
