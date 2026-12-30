package com.asindu.jinadasa_pos;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthIntegrationTest extends IntegrationTest {
    private String login(String user, String password) {
        return "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(user, password);
    }

    @Test
    void loginGivesWorkingTokenAndLogoutEndsIt() throws Exception {
        String body = post("/api/auth/login", null, login(" Cashier ", PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("CASHIER"))
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.token");
        get("/api/auth/me", token).andExpect(status().isOk()).andExpect(jsonPath("$.username").value("cashier"));
        post("/api/auth/logout", token, null).andExpect(status().isNoContent());
        get("/api/auth/me", token).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void wrongPasswordIsRefusedAndBlockedAfterFiveFailures() throws Exception {
        for (int i = 0; i < 5; i++) {
            post("/api/auth/login", null, login("cashier", "wrong-one")).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("The username or password is wrong."));
        }
        post("/api/auth/login", null, login("cashier", PASSWORD)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Too many wrong passwords. Try again in 5 minutes."));
    }

    @Test
    void missingOrBrokenTokenIsRefused() throws Exception {
        get("/api/settings", null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.path").value("/api/settings"));
        get("/api/settings", "not-a-token").andExpect(status().isUnauthorized());
        get("/api/settings", cashierToken + "x").andExpect(status().isUnauthorized());
    }

    @Test
    void cashierCannotUseOwnerAddresses() throws Exception {
        get("/api/users", cashierToken).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        get("/api/settings", cashierToken).andExpect(status().isOk());
        put("/api/settings", cashierToken, """
                {"hotelName":"X","address":"","phone":"","footerMessage":"","openingHours":"","cashierDiscountLimit":50,"fullPortionPrice":0,"fullPortionRecipePercent":100}""")
                .andExpect(status().isForbidden());
    }

    @Test
    void lastActiveOwnerIsProtected() throws Exception {
        put("/api/users/" + owner.getId(), ownerToken, "{\"role\":\"OWNER\",\"active\":false}")
                .andExpect(status().isUnprocessableContent());
        put("/api/users/" + owner.getId(), ownerToken, "{\"role\":\"CASHIER\",\"active\":true}")
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void deactivatingAUserEndsTheirLogin() throws Exception {
        put("/api/users/" + cashier.getId(), ownerToken, "{\"role\":\"CASHIER\",\"active\":false}")
                .andExpect(status().isOk());
        get("/api/settings", cashierToken).andExpect(status().isUnauthorized());
    }

    @Test
    void userRulesAreChecked() throws Exception {
        post("/api/users", ownerToken, "{\"username\":\"CASHIER\",\"password\":\"password2\",\"role\":\"CASHIER\"}")
                .andExpect(status().isConflict());
        post("/api/users", ownerToken, "{\"username\":\"new\",\"password\":\"short\",\"role\":\"CASHIER\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.password").exists())
                .andExpect(jsonPath("$.path").value("/api/users"));
    }

    @Test
    void corsAllowsOnlyTheConfiguredAddress() throws Exception {
        mvc.perform(options("/api/settings").header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
        mvc.perform(options("/api/settings").header(HttpHeaders.ORIGIN, "http://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden());
    }
}
