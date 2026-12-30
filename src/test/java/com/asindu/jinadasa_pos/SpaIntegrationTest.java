package com.asindu.jinadasa_pos;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SpaIntegrationTest extends IntegrationTest {
    @Test
    void pageAddressesOpenTheApp() throws Exception {
        for (String page : new String[]{"/index.html", "/orders/12", "/reports/revenue", "/login"}) {
            get(page, null).andExpect(status().isOk()).andExpect(content().string(containsString("Test page")))
                    .andExpect(header().string("Cache-Control", "no-cache"));
        }
    }

    @Test
    void apiAddressesAndMissingFilesNeverReturnThePage() throws Exception {
        get("/api/unknown", null).andExpect(status().isUnauthorized());
        get("/api/unknown", ownerToken).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        get("/assets/missing.js", null).andExpect(status().isNotFound());
        get("/missing.png", null).andExpect(status().isNotFound());
    }
}
