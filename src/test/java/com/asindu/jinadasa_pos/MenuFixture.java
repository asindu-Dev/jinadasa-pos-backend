package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

/** The menu from the spec example: chicken kottu at Rs. 900, using 150 g chicken and 2 rotti. */
public abstract class MenuFixture extends IntegrationTest {
    protected final LocalDate today = LocalDate.now(ZoneId.of("Asia/Colombo"));
    protected long chicken;
    protected long rotti;
    protected long egg;
    protected long extraEgg;
    protected long kottu;
    protected int chickenKottu;
    protected int plainKottu;

    @BeforeEach
    void createMenu() throws Exception {
        chicken = ingredient("Chicken", "WEIGHT", "10000", "12000");
        rotti = ingredient("Rotti", "PIECE", "100", "4000");
        egg = ingredient("Egg", "PIECE", "30", "1350");
        extraEgg = createId("/api/extras", ownerToken, "{\"name\":\"Extra egg\",\"price\":100,\"active\":true}");
        put("/api/extras/" + extraEgg + "/recipe", ownerToken, "{\"lines\":[{\"ingredientId\":%d,\"quantity\":1}]}".formatted(egg));
        long category = createId("/api/categories", ownerToken, "{\"name\":\"Kottu\",\"active\":true}");
        kottu = createId("/api/items", ownerToken, """
                {"name":"Kottu","categoryId":%d,"active":true,"fullPortion":true,"chooseInOrder":false,"extraIds":[%d],"variants":[
                {"name":"Chicken","price":900,"active":true},{"name":"Plain","price":500,"active":true}]}""".formatted(category, extraEgg));
        chickenKottu = jdbc.queryForObject("select id from item_variants where name = 'Chicken'", Integer.class);
        plainKottu = jdbc.queryForObject("select id from item_variants where name = 'Plain'", Integer.class);
        put("/api/variants/" + chickenKottu + "/recipe", ownerToken,
                "{\"lines\":[{\"ingredientId\":%d,\"quantity\":150},{\"ingredientId\":%d,\"quantity\":2}]}".formatted(chicken, rotti));
    }

    private long ingredient(String name, String unit, String quantity, String price) throws Exception {
        long id = createId("/api/ingredients", ownerToken,
                "{\"name\":\"%s\",\"unitType\":\"%s\",\"warningLevel\":10,\"active\":true}".formatted(name, unit));
        createId("/api/purchases", ownerToken, "{\"ingredientId\":%d,\"quantity\":%s,\"totalPrice\":%s,\"purchaseDate\":\"%s\"}"
                .formatted(id, quantity, price, today));
        return id;
    }

    protected BigDecimal stockOf(long ingredient) {
        return jdbc.queryForObject("select quantity from ingredients where id = ?", BigDecimal.class, ingredient);
    }

    protected String line(long variant, int quantity, String extras) {
        return "{\"variantId\":%d,\"quantity\":%d,\"fullPortion\":false,\"extras\":[%s]}".formatted(variant, quantity, extras);
    }

    protected String fullLine(long variant, int quantity, String extras) {
        return line(variant, quantity, extras).replace("\"fullPortion\":false", "\"fullPortion\":true");
    }

    /** more: other JSON fields, starting with a comma, such as a discount. */
    protected String order(UUID key, String lines, String total, String more) {
        return """
                {"requestKey":"%s","orderType":"DINE_IN","lines":[%s],"paymentMethod":"CASH","cashReceived":100000,
                "expectedTotal":%s%s}""".formatted(key, lines, total, more);
    }

    protected String order(String lines, String total, String more) {
        return order(UUID.randomUUID(), lines, total, more);
    }

    protected static final String TEN_PERCENT = ",\"discount\":{\"type\":\"PERCENT\",\"value\":10}";
}
