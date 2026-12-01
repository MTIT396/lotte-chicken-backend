package squid_team.project.lotte_chicken_backend.security;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import squid_team.project.lotte_chicken_backend.util.JwtUtil;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "POS_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${POS_TEST_DB_URL}", "spring.datasource.username=${POS_TEST_DB_USER:postgres}",
        "spring.datasource.password=${POS_TEST_DB_PASSWORD:}", "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.open-in-view=false", "spring.flyway.enabled=true", "spring.jpa.show-sql=false", "logging.level.FILTER-JWT=OFF"
})
class PermissionAuthorizationIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    JwtUtil jwt;
    MockMvc mvc;
    Long store, employee;
    String token;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        store = jdbc.queryForObject("INSERT INTO stores(id,store_code,name,address) VALUES (?,?,?,?) RETURNING id", Long.class,
                -5000 - new java.util.Random().nextInt(1000), "AUTH-" + UUID.randomUUID().toString().substring(0, 8), "Auth", "Address");
        employee = jdbc.queryForObject("INSERT INTO employees(store_id,employee_code,full_name,email,password,status) VALUES (?,?,?,?,?,'ACTIVE') RETURNING id", Long.class,
                store, "AUTH-" + UUID.randomUUID().toString().substring(0, 8), "Auth", UUID.randomUUID() + "@test.local", "unused");
        var role = jdbc.queryForObject("INSERT INTO roles(name,status) VALUES (?, 'ACTIVE') RETURNING id", Long.class, "AUTH_" + UUID.randomUUID().toString().substring(0, 8));
        jdbc.update("INSERT INTO employee_roles(employee_id,role_id) VALUES (?,?)", employee, role);
        token = jwt.generateToken(jdbc.queryForObject("SELECT email FROM employees WHERE id=?", String.class, employee), 60000L);
    }

    ResultActions requestGet(String path) throws Exception {
        return mvc.perform(get("/api/v1" + path).header("Authorization", "Bearer " + token));
    }

    void grant(String code) {
        jdbc.update("INSERT INTO role_permissions(role_id,permission_id) SELECT er.role_id,p.id FROM employee_roles er CROSS JOIN permissions p WHERE er.employee_id=? AND p.permission_code=?", employee, code);
    }

    @Test
    void authenticatedUserWithoutPermissionGetsForbidden() throws Exception {
        requestGet("/stores").andExpect(status().isForbidden());
        grant("STORE_VIEW");
        requestGet("/stores").andExpect(status().isOk());
    }

    @Test
    void inactiveEmployeeAndStoreAreRejectedBeforeAuthorization() throws Exception {
        jdbc.update("UPDATE employees SET status='SUSPENDED' WHERE id=?", employee);
        requestGet("/stores").andExpect(status().isUnauthorized());
        jdbc.update("UPDATE employees SET status='ACTIVE' WHERE id=?", employee);
        jdbc.update("UPDATE stores SET status='INACTIVE' WHERE id=?", store);
        requestGet("/stores").andExpect(status().isUnauthorized());
    }

    @Test
    void managementRoutesUseDistinctPermissions() throws Exception {
        grant("STORE_VIEW");
        requestGet("/stores").andExpect(status().isOk());
        mvc.perform(post("/api/v1/stores").header("Authorization", "Bearer " + token)
                        .contentType("application/json").content("{\"storeCode\":\"X\",\"name\":\"X\",\"address\":\"X\"}"))
                .andExpect(status().isForbidden());
        grant("STORE_CREATE");
        mvc.perform(post("/api/v1/stores").header("Authorization", "Bearer " + token)
                        .contentType("application/json").content("{\"storeCode\":\"X-" + UUID.randomUUID().toString().substring(0, 6) + "\",\"name\":\"X\",\"address\":\"X\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void storeScopedRoutesRejectOtherStoreIds() throws Exception {
        grant("INVENTORY_VIEW");
        mvc.perform(get("/api/v1/inventory?storeId=" + (store + 999)).header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
    }

    @Test
    void paymentAndOrderPermissionsRemainMapped() throws Exception {
        grant("ORDER_VIEW");
        requestGet("/orders").andExpect(status().isOk());
        requestGet("/payments").andExpect(status().isForbidden());
        grant("PAYMENT_VIEW");
        requestGet("/payments").andExpect(status().isOk());
    }
}




