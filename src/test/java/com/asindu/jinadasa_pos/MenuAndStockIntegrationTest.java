package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MenuAndStockIntegrationTest extends IntegrationTest {
    private final LocalDate today = LocalDate.now(ZoneId.of("Asia/Colombo"));

    private long ingredient(String name, String unit) throws Exception {
        return createId("/api/ingredients", ownerToken,
                "{\"name\":\"%s\",\"unitType\":\"%s\",\"warningLevel\":3000,\"active\":true}".formatted(name, unit));
    }

    private String purchase(long ingredient, String quantity, String price, LocalDate date) {
        return "{\"ingredientId\":%d,\"quantity\":%s,\"totalPrice\":%s,\"purchaseDate\":\"%s\"}"
                .formatted(ingredient, quantity, price, date);
    }

    @Test
    void purchasesUpdateStockAndAverageCost() throws Exception {
        long chicken = ingredient("Chicken", "WEIGHT");
        createId("/api/purchases", ownerToken, purchase(chicken, "5000", "5500", today));
        createId("/api/purchases", ownerToken, purchase(chicken, "10000", "12000", today));
        get("/api/ingredients/" + chicken, ownerToken)
                .andExpect(jsonPath("$.quantity").value(15000.0))
                .andExpect(jsonPath("$.averageCost").value(1.166667))
                .andExpect(jsonPath("$.low").value(false));
        get("/api/ingredients/" + chicken + "/movements", ownerToken).andExpect(jsonPath("$", hasSize(2)));
        post("/api/purchases", ownerToken, purchase(chicken, "1", "1", today.plusDays(1)))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void wasteAndCountChangeQuantityButNotCost() throws Exception {
        long chicken = ingredient("Chicken", "WEIGHT");
        createId("/api/purchases", ownerToken, purchase(chicken, "5000", "5000", today));
        String body = "{\"ingredientId\":" + chicken + ",\"type\":\"%s\",\"quantity\":%s,\"reason\":\"Checked\"}";
        post("/api/stock-adjustments", ownerToken, body.formatted("WASTE", "500"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(4500.0));
        post("/api/stock-adjustments", ownerToken, body.formatted("COUNT", "2900"))
                .andExpect(jsonPath("$.quantity").value(2900.0)).andExpect(jsonPath("$.low").value(true))
                .andExpect(jsonPath("$.averageCost").value(1.0));
        get("/api/ingredients/" + chicken + "/movements", ownerToken)
                .andExpect(jsonPath("$[0].type").value("COUNT")).andExpect(jsonPath("$[0].quantityChange").value(-1600.0))
                .andExpect(jsonPath("$[1].type").value("WASTE"));
    }

    @Test
    void costCorrectionKeepsOldAndNewValues() throws Exception {
        long rice = ingredient("Rice", "WEIGHT");
        createId("/api/purchases", ownerToken, purchase(rice, "1000", "2200", today));
        post("/api/ingredients/" + rice + "/cost-correction", ownerToken, "{\"newCost\":0.22,\"reason\":\"Typing mistake\"}")
                .andExpect(jsonPath("$.averageCost").value(0.22));
        get("/api/ingredients/" + rice + "/cost-corrections", ownerToken)
                .andExpect(jsonPath("$[0].oldCost").value(2.2)).andExpect(jsonPath("$[0].username").value("owner"));
    }

    @Test
    void usedIngredientKeepsItsUnitAndStaysActiveWhileInARecipe() throws Exception {
        long egg = ingredient("Egg", "PIECE");
        long extra = createId("/api/extras", ownerToken, "{\"name\":\"Extra egg\",\"price\":100,\"active\":true}");
        put("/api/extras/" + extra + "/recipe", ownerToken, "{\"lines\":[{\"ingredientId\":%d,\"quantity\":1}]}".formatted(egg))
                .andExpect(status().isOk());
        String body = "{\"name\":\"Egg\",\"unitType\":\"%s\",\"warningLevel\":0,\"active\":%s}";
        put("/api/ingredients/" + egg, ownerToken, body.formatted("WEIGHT", "true")).andExpect(status().isUnprocessableContent());
        put("/api/ingredients/" + egg, ownerToken, body.formatted("PIECE", "false")).andExpect(status().isUnprocessableContent());
        put("/api/ingredients/" + egg, ownerToken, body.formatted("PIECE", "true")).andExpect(status().isOk());
    }

    @Test
    void itemsHaveVariantsExtrasAndRecipes() throws Exception {
        long chicken = ingredient("Chicken", "WEIGHT");
        createId("/api/purchases", ownerToken, purchase(chicken, "1000", "1200", today));
        long category = createId("/api/categories", ownerToken, "{\"name\":\"Kottu\",\"active\":true}");
        long extra = createId("/api/extras", ownerToken, "{\"name\":\"Cheese\",\"price\":250,\"active\":true}");
        String item = """
                {"name":"Kottu","categoryId":%d,"active":true,"fullPortion":true,"chooseInOrder":false,"extraIds":[%d],"variants":[
                {"name":"Chicken","price":900,"active":true},{"name":"Veg","price":600,"active":true}]}""".formatted(category, extra);
        int variant = created("/api/items", ownerToken, item, "$.variants[0].id");

        put("/api/variants/" + variant + "/recipe", ownerToken,
                "{\"lines\":[{\"ingredientId\":%d,\"quantity\":150}]}".formatted(chicken))
                .andExpect(jsonPath("$.cost").value(180.0)).andExpect(jsonPath("$.profit").value(720.0));
        // Saving again replaces the recipe.
        put("/api/variants/" + variant + "/recipe", ownerToken,
                "{\"lines\":[{\"ingredientId\":%d,\"quantity\":200}]}".formatted(chicken)).andExpect(status().isOk());
        get("/api/variants/" + variant + "/recipe", ownerToken).andExpect(jsonPath("$.lines", hasSize(1)))
                .andExpect(jsonPath("$.lines[0].quantity").value(200.0));

        get("/api/items", cashierToken).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].variants[0].hasRecipe").value(true))
                .andExpect(jsonPath("$[0].variants[1].hasRecipe").value(false))
                .andExpect(jsonPath("$[0].extras[0].name").value("Cheese"));
        post("/api/items", ownerToken, item).andExpect(status().isConflict());
        post("/api/items", ownerToken, item.replace("\"Kottu\"", "\"New\"").replace("900", "0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors['variants[0].price']").exists());
    }

    @Test
    void ownerLetsTheCashierChooseTheVariantInTheOrder() throws Exception {
        long category = createId("/api/categories", ownerToken, "{\"name\":\"Drinks\",\"active\":true}");
        String drinks = """
                {"name":"Drinks","categoryId":%d,"active":true,"fullPortion":false,"chooseInOrder":true,"extraIds":[],"variants":[
                {"name":"Cola","price":160,"active":true},{"name":"Pepsi","price":160,"active":true}]}""".formatted(category);
        createId("/api/items", ownerToken, drinks);
        get("/api/items", cashierToken).andExpect(jsonPath("$[0].chooseInOrder").value(true));
        post("/api/items", ownerToken, drinks.replace("\"chooseInOrder\":true,", "")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.chooseInOrder").exists());
    }

    @Test
    void variantsCannotBeDeleted() throws Exception {
        long category = createId("/api/categories", ownerToken, "{\"name\":\"Rice\",\"active\":true}");
        long item = createId("/api/items", ownerToken, """
                {"name":"Fried rice","categoryId":%d,"active":true,"fullPortion":true,"chooseInOrder":false,"extraIds":[],
                "variants":[{"name":"Egg","price":700,"active":true}]}""".formatted(category));
        put("/api/items/" + item, ownerToken, """
                {"name":"Fried rice","categoryId":%d,"active":true,"fullPortion":true,"chooseInOrder":false,"extraIds":[],
                "variants":[{"name":"Veg","price":500,"active":true}]}""".formatted(category))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void cashierCannotSeeCostsOrChangeTheMenu() throws Exception {
        for (String url : new String[]{"/api/ingredients", "/api/purchases", "/api/variants/1/recipe", "/api/extras/1/recipe"}) {
            get(url, cashierToken).andExpect(status().isForbidden());
        }
        post("/api/categories", cashierToken, "{\"name\":\"X\",\"active\":true}").andExpect(status().isForbidden());
        post("/api/extras", cashierToken, "{\"name\":\"X\",\"price\":1,\"active\":true}").andExpect(status().isForbidden());
        post("/api/stock-adjustments", cashierToken, "{}").andExpect(status().isForbidden());
    }
}
