package com.asindu.jinadasa_pos;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ItemImageIntegrationTest extends MenuFixture {
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};
    private String item;

    @BeforeEach
    void findItem() {
        item = "/api/items/" + jdbc.queryForObject("select item_id from item_variants where id = ?", Long.class, chickenKottu);
    }

    private ResultActions upload(String url, String token, byte[] data) throws Exception {
        return mvc.perform(request(HttpMethod.PUT, url + "/image").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_OCTET_STREAM).content(data));
    }

    private String version() throws Exception {
        return JsonPath.read(get(item, ownerToken).andReturn().getResponse().getContentAsString(), "$.imageVersion");
    }

    @Test
    void ownerAddsReplacesAndRemovesAPhoto() throws Exception {
        get(item, ownerToken).andExpect(jsonPath("$.imageVersion").isEmpty());
        get(item + "/image", ownerToken).andExpect(status().isNotFound());

        upload(item, ownerToken, JPEG).andExpect(status().isOk()).andExpect(jsonPath("$.imageVersion").isNotEmpty());
        String first = version();
        get(item + "/image", cashierToken).andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg")).andExpect(content().bytes(JPEG));

        upload(item, ownerToken, PNG).andExpect(status().isOk());
        assertNotEquals(first, version());
        get(item + "/image", cashierToken).andExpect(content().contentType("image/png")).andExpect(content().bytes(PNG));

        call(HttpMethod.DELETE, item + "/image", ownerToken, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.imageVersion").isEmpty());
        get(item + "/image", ownerToken).andExpect(status().isNotFound());
    }

    @Test
    void onlyTheOwnerChangesPhotosAndSignInIsNeededToSeeThem() throws Exception {
        upload(item, cashierToken, JPEG).andExpect(status().isForbidden());
        call(HttpMethod.DELETE, item + "/image", cashierToken, null).andExpect(status().isForbidden());
        get(item + "/image", null).andExpect(status().isUnauthorized());
    }

    @Test
    void variantsHaveTheirOwnPhotos() throws Exception {
        String variant = "/api/variants/" + chickenKottu;
        upload(variant, cashierToken, JPEG).andExpect(status().isForbidden());
        upload(variant, ownerToken, "text".getBytes()).andExpect(status().isUnprocessableContent());
        upload("/api/variants/999999", ownerToken, JPEG).andExpect(status().isNotFound());
        upload(variant, ownerToken, JPEG).andExpect(status().isOk()).andExpect(jsonPath("$.imageVersion").isNotEmpty());

        get(variant + "/image", cashierToken).andExpect(status().isOk()).andExpect(content().bytes(JPEG));
        get(variant + "/image", null).andExpect(status().isUnauthorized());
        get("/api/variants/" + plainKottu + "/image", cashierToken).andExpect(status().isNotFound());
        // The recipe shows costs, so it stays closed to cashiers.
        get(variant + "/recipe", cashierToken).andExpect(status().isForbidden());
        get(item, cashierToken).andExpect(jsonPath("$.imageVersion").isEmpty())
                .andExpect(jsonPath("$.variants[0].imageVersion").isNotEmpty())
                .andExpect(jsonPath("$.variants[1].imageVersion").isEmpty());

        call(HttpMethod.DELETE, variant + "/image", cashierToken, null).andExpect(status().isForbidden());
        call(HttpMethod.DELETE, variant + "/image", ownerToken, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.imageVersion").isEmpty());
        get(variant + "/image", ownerToken).andExpect(status().isNotFound());
    }

    @Test
    void onlyRealPhotosOfALimitedSizeAreAccepted() throws Exception {
        upload(item, ownerToken, "<svg onload='alert(1)'/>".getBytes()).andExpect(status().isUnprocessableContent());
        byte[] large = new byte[1024 * 1024 + 1];
        System.arraycopy(JPEG, 0, large, 0, 3);
        upload(item, ownerToken, large).andExpect(status().isUnprocessableContent());
        upload("/api/items/999999", ownerToken, JPEG).andExpect(status().isNotFound());
        get(item, ownerToken).andExpect(jsonPath("$.imageVersion").isEmpty());
    }
}
