package com.asindu.jinadasa_pos;

import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.enums.Role;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.security.JwtService;
import com.asindu.jinadasa_pos.security.LoginAttempts;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** Runs the whole application against a MySQL test database, which is emptied before each test. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegrationTest {
    protected static final String PASSWORD = "password1";

    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected UserRepository users;
    @Autowired private PasswordEncoder passwords;
    @Autowired private JwtService jwt;
    @Autowired private LoginAttempts attempts;

    protected User owner;
    protected User cashier;
    protected String ownerToken;
    protected String cashierToken;

    @BeforeEach
    void resetDatabase() {
        String database = jdbc.queryForObject("select database()", String.class);
        if (database == null || !database.endsWith("_test")) {
            throw new IllegalStateException("Tests delete all data and may only use a database ending in _test");
        }
        List<String> tables = jdbc.queryForList("select table_name from information_schema.tables where table_schema = database()"
                + " and table_name not in ('flyway_schema_history', 'settings', 'bill_counter')", String.class);
        jdbc.execute((java.sql.Connection c) -> {
            try (var s = c.createStatement()) {
                s.execute("set foreign_key_checks = 0");
                for (String t : tables) {
                    s.execute("delete from " + t);
                }
                s.execute("set foreign_key_checks = 1");
            }
            return null;
        });
        jdbc.update("update bill_counter set last_number = 0");
        jdbc.update("update settings set hotel_name = 'Jinadasa Hotel', cashier_discount_limit = 10,"
                + " full_portion_price = 200, full_portion_recipe_percent = 150,"
                + " opening_hours = '', founded_year = null, image_version = null");
        attempts.clear();
        owner = addUser("owner", Role.OWNER);
        cashier = addUser("cashier", Role.CASHIER);
        ownerToken = jwt.createToken(owner);
        cashierToken = jwt.createToken(cashier);
    }

    private User addUser(String name, Role role) {
        User u = new User();
        u.setUsername(name);
        u.setPasswordHash(passwords.encode(PASSWORD));
        u.setRole(role);
        return users.save(u);
    }

    protected ResultActions call(HttpMethod method, String url, String token, String body) throws Exception {
        var r = request(method, url);
        if (token != null) {
            r.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            r.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mvc.perform(r);
    }

    protected ResultActions get(String url, String token) throws Exception {
        return call(HttpMethod.GET, url, token, null);
    }

    protected ResultActions post(String url, String token, String body) throws Exception {
        return call(HttpMethod.POST, url, token, body);
    }

    protected ResultActions put(String url, String token, String body) throws Exception {
        return call(HttpMethod.PUT, url, token, body);
    }

    /** Creates something, checks for 201 and returns a value from the response. */
    protected <T> T created(String url, String token, String body, String path) throws Exception {
        var response = post(url, token, body).andReturn().getResponse();
        if (response.getStatus() != 201) {
            throw new AssertionError(url + " returned " + response.getStatus() + ": " + response.getContentAsString());
        }
        return JsonPath.read(response.getContentAsString(), path);
    }

    protected long createId(String url, String token, String body) throws Exception {
        return this.<Number>created(url, token, body, "$.id").longValue();
    }
}
