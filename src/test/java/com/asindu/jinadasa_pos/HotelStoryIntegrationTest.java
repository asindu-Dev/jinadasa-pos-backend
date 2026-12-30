package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Year;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HotelStoryIntegrationTest extends IntegrationTest {
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
    private static final String IMAGE = "/api/settings/image";

    private String settings(String year) {
        return """
                {"hotelName":"Jinadasa Hotel","address":"","phone":"","footerMessage":"","openingHours":" 8.00 - 12.00 ","foundedYear":%s,
                "cashierDiscountLimit":10,"fullPortionPrice":200,"fullPortionRecipePercent":150}""".formatted(year);
    }

    private ResultActions upload(String token, byte[] data) throws Exception {
        return mvc.perform(request(HttpMethod.PUT, IMAGE).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_OCTET_STREAM).content(data));
    }

    @Test
    void ownerSetsTheHoursAndYearAndCashiersSeeThem() throws Exception {
        put("/api/settings", ownerToken, settings("2000")).andExpect(status().isOk());
        get("/api/settings", cashierToken).andExpect(jsonPath("$.openingHours").value("8.00 - 12.00"))
                .andExpect(jsonPath("$.foundedYear").value(2000));
        put("/api/settings", ownerToken, settings("null")).andExpect(status().isOk())
                .andExpect(jsonPath("$.foundedYear").isEmpty());
        for (int year : new int[]{1799, Year.now(ZoneId.of("Asia/Colombo")).getValue() + 1}) {
            put("/api/settings", ownerToken, settings(String.valueOf(year))).andExpect(status().is4xxClientError());
        }
    }

    @Test
    void ownerChangesTheHotelPhoto() throws Exception {
        get(IMAGE, cashierToken).andExpect(status().isNotFound());
        upload(cashierToken, JPEG).andExpect(status().isForbidden());
        upload(ownerToken, "text".getBytes()).andExpect(status().isUnprocessableContent());
        upload(ownerToken, JPEG).andExpect(status().isOk()).andExpect(jsonPath("$.imageVersion").isNotEmpty());
        get(IMAGE, cashierToken).andExpect(status().isOk()).andExpect(content().contentType("image/jpeg")).andExpect(content().bytes(JPEG));
        get(IMAGE, null).andExpect(status().isUnauthorized());

        // Saving the settings keeps the photo.
        put("/api/settings", ownerToken, settings("2000")).andExpect(jsonPath("$.imageVersion").isNotEmpty());

        call(HttpMethod.DELETE, IMAGE, cashierToken, null).andExpect(status().isForbidden());
        call(HttpMethod.DELETE, IMAGE, ownerToken, null).andExpect(status().isOk()).andExpect(jsonPath("$.imageVersion").isEmpty());
        get(IMAGE, ownerToken).andExpect(status().isNotFound());
    }
}
