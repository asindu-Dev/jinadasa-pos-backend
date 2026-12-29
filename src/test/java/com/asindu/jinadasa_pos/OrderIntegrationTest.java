package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Test numbers refer to the acceptance checks in spec section 9. */
class OrderIntegrationTest extends MenuFixture {

    @Test
    void check2And3_specExampleGivesExactFiguresAndReducesStock() throws Exception {
        long id = createId("/api/orders", ownerToken, order(line(chickenKottu, 2, ""), "1620", TEN_PERCENT));
        assertThat(stockOf(chicken)).isEqualByComparingTo("9700");
        assertThat(stockOf(rotti)).isEqualByComparingTo("96");
        get("/api/orders/" + id, ownerToken)
                .andExpect(jsonPath("$.billNumber").value(1))
                .andExpect(jsonPath("$.subtotal").value(1800.0)).andExpect(jsonPath("$.discountAmount").value(180.0))
                .andExpect(jsonPath("$.total").value(1620.0)).andExpect(jsonPath("$.cost").value(520.0))
                .andExpect(jsonPath("$.profit").value(1100.0)).andExpect(jsonPath("$.marginPercent").value(67.9))
                .andExpect(jsonPath("$.change").value(98380.0));
    }

    @Test
    void cashierNeverReceivesCosts() throws Exception {
        long id = createId("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", ""));
        get("/api/orders/" + id, cashierToken).andExpect(jsonPath("$.total").value(900.0))
                .andExpect(jsonPath("$.cost").doesNotExist()).andExpect(jsonPath("$.profit").doesNotExist())
                .andExpect(jsonPath("$.marginPercent").doesNotExist());
    }

    @Test
    void check4_discountAboveSubtotalIsRefused() throws Exception {
        post("/api/orders", ownerToken, order(line(chickenKottu, 1, ""), "0", ",\"discount\":{\"type\":\"AMOUNT\",\"value\":901}"))
                .andExpect(status().isUnprocessableContent());
        assertThat(stockOf(chicken)).isEqualByComparingTo("10000");
    }

    @Test
    void check5_shortStockWarnsButCanBeSold() throws Exception {
        String lines = line(chickenKottu, 51, "");
        post("/api/orders/check-stock", cashierToken, "{\"lines\":[" + lines + "]}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.shortIngredients", contains("Rotti")));
        createId("/api/orders", cashierToken, order(lines, "45900", ""));
        assertThat(stockOf(rotti)).isEqualByComparingTo("-2");
        post("/api/orders/check-stock", cashierToken, "{\"lines\":[" + line(plainKottu, 1, "") + "]}")
                .andExpect(jsonPath("$.shortIngredients", empty()));
    }

    @Test
    void check6_laterChangesDoNotAlterOldOrders() throws Exception {
        long id = createId("/api/orders", ownerToken, order(line(chickenKottu, 1, ""), "900", ""));
        jdbc.update("update item_variants set price = 1500, name = 'New name' where id = ?", chickenKottu);
        jdbc.update("update ingredients set average_cost = 50");
        jdbc.update("update recipe_lines set quantity = 999");
        get("/api/orders/" + id, ownerToken).andExpect(jsonPath("$.total").value(900.0))
                .andExpect(jsonPath("$.cost").value(260.0)).andExpect(jsonPath("$.lines[0].variantName").value("Chicken"));
        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\"Test\"}").andExpect(status().isOk());
        assertThat(stockOf(chicken)).isEqualByComparingTo("10000");
    }

    @Test
    void check7_cancellingReturnsIngredientsOnce() throws Exception {
        String extra = "{\"extraId\":%d,\"quantityPerPortion\":1}".formatted(extraEgg);
        long id = createId("/api/orders", cashierToken, order(line(chickenKottu, 2, extra) + "," + line(chickenKottu, 1, ""), "2900", ""));
        post("/api/orders/" + id + "/cancel", cashierToken, "{\"reason\":\"Wrong\"}").andExpect(status().isForbidden());
        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\" \"}").andExpect(status().isBadRequest());
        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\"Wrong\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED")).andExpect(jsonPath("$.cancelledBy").value("owner"));
        post("/api/orders/" + id + "/cancel", ownerToken, "{\"reason\":\"Again\"}").andExpect(status().isUnprocessableContent());
        assertThat(stockOf(chicken)).isEqualByComparingTo("10000");
        assertThat(stockOf(rotti)).isEqualByComparingTo("100");
        assertThat(stockOf(egg)).isEqualByComparingTo("30");
    }

    @Test
    void check8_sameCheckoutIsSavedOnce() throws Exception {
        String body = order(line(chickenKottu, 1, ""), "900", "");
        long first = createId("/api/orders", cashierToken, body);
        assertThat(createId("/api/orders", cashierToken, body)).isEqualTo(first);
        assertThat(stockOf(rotti)).isEqualByComparingTo("98");
    }

    @Test
    void check8_simultaneousCheckoutsStayCorrect() throws Exception {
        String repeated = order(UUID.randomUUID(), line(chickenKottu, 1, ""), "900", "");
        List<Callable<Integer>> calls = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            calls.add(() -> post("/api/orders", cashierToken, repeated).andReturn().getResponse().getStatus());
            calls.add(() -> post("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", ""))
                    .andReturn().getResponse().getStatus());
        }
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            for (Future<Integer> f : pool.invokeAll(calls)) {
                assertThat(f.get()).isEqualTo(201);
            }
        } finally {
            pool.shutdown();
        }
        // One repeated checkout and four different ones.
        assertThat(jdbc.queryForList("select bill_number from orders order by id", Long.class))
                .containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L);
        assertThat(stockOf(rotti)).isEqualByComparingTo("90");
    }

    @Test
    void check13_extrasAreChargedAndDeductedPerPortion() throws Exception {
        String extra = "{\"extraId\":%d,\"quantityPerPortion\":1}".formatted(extraEgg);
        long id = createId("/api/orders", cashierToken, order(line(chickenKottu, 2, extra), "2000", ""));
        assertThat(stockOf(egg)).isEqualByComparingTo("28");
        get("/api/orders/" + id, cashierToken).andExpect(jsonPath("$.lines[0].dishAmount").value(1800.0))
                .andExpect(jsonPath("$.lines[0].extras[0].quantity").value(2))
                .andExpect(jsonPath("$.lines[0].extras[0].amount").value(200.0));
    }

    @Test
    void check14_largeCashierDiscountNeedsTheOwner() throws Exception {
        for (String discount : new String[]{"{\"type\":\"PERCENT\",\"value\":20}", "{\"type\":\"AMOUNT\",\"value\":180}"}) {
            String more = ",\"discount\":" + discount;
            String lines = line(chickenKottu, 1, "");
            post("/api/orders", cashierToken, order(lines, "720", more)).andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.code").value("DISCOUNT_LIMIT_EXCEEDED"));
            String approval = more + ",\"ownerApproval\":{\"username\":\"%s\",\"password\":\"%s\"}";
            post("/api/orders", cashierToken, order(lines, "720", approval.formatted("owner", "wrong")))
                    .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("OWNER_APPROVAL_FAILED"));
            post("/api/orders", cashierToken, order(lines, "720", approval.formatted("cashier", PASSWORD)))
                    .andExpect(status().isUnprocessableContent());
            post("/api/orders", cashierToken, order(lines, "720", approval.formatted("owner", PASSWORD)))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.discountApprovedBy").value("owner"))
                    .andExpect(jsonPath("$.cashier").value("cashier"));
        }
        createId("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "810", TEN_PERCENT));
    }

    @Test
    void wrongTotalOrTooLittleCashSavesNothing() throws Exception {
        post("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "850", "")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("PRICE_CHANGED"))
                .andExpect(jsonPath("$.message").value("Prices have changed. The new total is Rs. 900.00. Check the order and try again."));
        post("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", "").replace("100000", "899.99"))
                .andExpect(status().isUnprocessableContent());
        assertThat(jdbc.queryForObject("select count(*) from orders", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select last_number from bill_counter", Integer.class)).isZero();
    }

    @Test
    void inactiveDishesCannotBeSold() throws Exception {
        jdbc.update("update items set active = 0");
        post("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", "")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("ITEM_UNAVAILABLE"));
    }

    @Test
    void customersHaveUniquePhonesAndHistory() throws Exception {
        String body = "{\"name\":\"Kamala\",\"phone\":\"%s\",\"active\":true}";
        long customer = createId("/api/customers", cashierToken, body.formatted("077-123 4567"));
        post("/api/customers", cashierToken, body.formatted("+94771234567")).andExpect(status().isConflict());
        post("/api/customers", cashierToken, body.formatted("call me")).andExpect(status().isBadRequest());
        long first = createId("/api/orders", cashierToken, order(line(plainKottu, 1, ""), "500", ",\"customerId\":" + customer));
        createId("/api/orders", cashierToken, order(line(chickenKottu, 1, ""), "900", ",\"customerId\":" + customer));
        post("/api/orders/" + first + "/cancel", ownerToken, "{\"reason\":\"Test\"}");
        get("/api/customers/" + customer, cashierToken).andExpect(jsonPath("$.totalSpent").value(900.0));
        get("/api/customers/" + customer + "/orders", cashierToken).andExpect(jsonPath("$", hasSize(2)));
        get("/api/customers?search=123 45", cashierToken).andExpect(jsonPath("$", hasSize(1)));
        get("/api/customers?search=zzz", cashierToken).andExpect(jsonPath("$", empty()));
        createId("/api/orders", cashierToken, order(line(plainKottu, 1, ""), "500", ""));

        get("/api/orders", cashierToken).andExpect(jsonPath("$.totalElements").value(3));
        get("/api/orders?search=kamala&date=" + today, cashierToken).andExpect(jsonPath("$.totalElements").value(2));
        get("/api/orders?search=000003", cashierToken).andExpect(jsonPath("$.content[0].billNumber").value(3))
                .andExpect(jsonPath("$.totalElements").value(1));
        get("/api/orders?date=" + today.minusDays(1), cashierToken).andExpect(jsonPath("$.totalElements").value(0));
    }
}
