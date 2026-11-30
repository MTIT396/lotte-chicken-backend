package squid_team.project.lotte_chicken_backend;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Opt in with a dedicated, empty PostgreSQL database; never uses the application database.
 */
@EnabledIfEnvironmentVariable(named = "LOTTE_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${LOTTE_TEST_DB_URL}",
        "spring.datasource.username=${LOTTE_TEST_DB_USER:lotte_test}",
        "spring.datasource.password=${LOTTE_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true", "spring.jpa.show-sql=false"
})
@Transactional
class LotteChickenBackendApplicationTests {
    @Autowired
    WebApplicationContext context;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    PasswordEncoder passwords;
    @Autowired
    jakarta.persistence.EntityManager entityManager;
    MockMvc mvc;
    Long storeId, employeeId;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        storeId = jdbc.queryForObject("INSERT INTO stores(store_code,name,address) VALUES ('TEST','Test Store','Address') RETURNING id", Long.class);
        employeeId = jdbc.queryForObject("INSERT INTO employees(store_id,employee_code,full_name,email,password,status) VALUES (?,?,?,?,?,'ACTIVE') RETURNING id",
                Long.class, storeId, "ADMIN-TEST", "Admin Test", "admin@test.local", passwords.encode("TestPassword123"));
        jdbc.update("INSERT INTO employee_roles(employee_id,role_id) SELECT ?,id FROM roles WHERE name='ADMIN'", employeeId);
    }

    private ResultActions request(String method, String path, String json) throws Exception {
        var builder = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request(org.springframework.http.HttpMethod.valueOf(method), path)
                .with(httpBasic("admin@test.local", "TestPassword123"));
        if (json != null) builder.contentType("application/json").content(json);
        return mvc.perform(builder);
    }

    @Test
    void authenticationAndAdminBoundary() throws Exception {
        mvc.perform(get("/api/v1/roles")).andExpect(status().isUnauthorized());
        request("GET", "/api/v1/roles", null).andExpect(status().isOk());
        request("GET", "/api/v1/permissions", null).andExpect(status().isOk());
        request("GET", "/api/v1/employees", null).andExpect(status().isOk());
        request("GET", "/api/v1/stores", null).andExpect(status().isOk());
        jdbc.update("DELETE FROM employee_roles WHERE employee_id=?", employeeId);
        entityManager.clear();
        mvc.perform(put("/api/v1/employees/" + employeeId + "/roles").with(httpBasic("admin@test.local", "TestPassword123"))
                .contentType("application/json").content("{\"roleIds\":[1]}")).andExpect(status().isForbidden());
    }

    @Test
    void rolePermissionLifecycle() throws Exception {
        request("POST", "/api/v1/permissions", "{\"permissionCode\":\"CUSTOM_VIEW\",\"name\":\"Custom\",\"module\":\"CUSTOM\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("ACTIVE"));
        Long permission = jdbc.queryForObject("SELECT id FROM permissions WHERE permission_code='CUSTOM_VIEW'", Long.class);
        request("POST", "/api/v1/roles", "{\"name\":\"custom\",\"description\":\"Custom role\"}").andExpect(status().isCreated());
        Long role = jdbc.queryForObject("SELECT id FROM roles WHERE name='CUSTOM'", Long.class);
        request("GET", "/api/v1/roles/" + role, null).andExpect(status().isOk());
        request("PUT", "/api/v1/roles/" + role, "{\"description\":\"Updated\"}").andExpect(jsonPath("$.data.description").value("Updated"));
        request("PUT", "/api/v1/roles/" + role + "/permissions", "{\"permissionIds\":[" + permission + "]}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.permissions[0].permissionCode").value("CUSTOM_VIEW"));
        request("GET", "/api/v1/permissions/modules", null).andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray());
        request("PUT", "/api/v1/permissions/" + permission, "{\"name\":\"Updated\"}").andExpect(status().isOk());
        request("GET", "/api/v1/permissions/" + permission, null).andExpect(jsonPath("$.data.name").value("Updated"));
        request("GET", "/api/v1/permissions?module=CUSTOM&status=ACTIVE&page=0&size=1", null).andExpect(jsonPath("$.data.total_elements").value(1));
        request("DELETE", "/api/v1/permissions/" + permission, null).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        request("PUT", "/api/v1/roles/" + role + "/permissions", "{\"permissionIds\":[" + permission + "]}").andExpect(status().isBadRequest());
        request("PUT", "/api/v1/roles/" + role + "/permissions", "{\"permissionIds\":[]}").andExpect(status().isOk());
        request("DELETE", "/api/v1/roles/" + role, null).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        request("PUT", "/api/v1/employees/" + employeeId + "/roles", "{\"roleIds\":[" + role + "]}").andExpect(status().isBadRequest());
    }

    @Test
    void storeEmployeeLifecycleAndFilters() throws Exception {
        request("POST", "/api/v1/stores", "{\"storeCode\":\"BRANCH\",\"name\":\"Branch\",\"address\":\"Address\"}").andExpect(status().isCreated());
        Long branch = jdbc.queryForObject("SELECT id FROM stores WHERE store_code='BRANCH'", Long.class);
        request("PUT", "/api/v1/stores/" + branch, "{\"name\":\"New Branch\"}").andExpect(jsonPath("$.data.address").value("Address"));
        request("GET", "/api/v1/stores/" + branch, null).andExpect(status().isOk());
        request("GET", "/api/v1/stores?keyword=BRANCH&status=ACTIVE", null).andExpect(jsonPath("$.data.total_elements").value(1));
        String body = "{\"storeId\":" + branch + ",\"employeeCode\":\"E001\",\"fullName\":\"Nguyen Test\",\"email\":\"employee@test.local\",\"password\":\"TestPassword123\"}";
        request("POST", "/api/v1/employees", body).andExpect(status().isCreated()).andExpect(jsonPath("$.data.password").doesNotExist());
        Long employee = jdbc.queryForObject("SELECT id FROM employees WHERE employee_code='E001'", Long.class);
        request("GET", "/api/v1/employees/" + employee, null).andExpect(status().isOk());
        request("PUT", "/api/v1/employees/" + employee, "{\"fullName\":\"Nguyen Updated\"}").andExpect(status().isOk());
        request("PATCH", "/api/v1/employees/" + employee + "/status", "{\"status\":\"ACTIVE\"}").andExpect(status().isOk());
        request("GET", "/api/v1/employees?page=0&size=10&keyword=nguyen&status=ACTIVE", null)
                .andExpect(jsonPath("$.data.current_page").value(0)).andExpect(jsonPath("$.data.total_elements").value(1));
        Long staff = jdbc.queryForObject("SELECT id FROM roles WHERE name='STAFF'", Long.class);
        request("PUT", "/api/v1/employees/" + employee + "/roles", "{\"roleIds\":[" + staff + "]}").andExpect(status().isOk());
        request("GET", "/api/v1/employees/" + employee + "/roles", null).andExpect(jsonPath("$.data[0].name").value("STAFF"));
        request("PUT", "/api/v1/employees/" + employee + "/roles", "{\"roleIds\":[]}").andExpect(jsonPath("$.data").isEmpty());
        request("PATCH", "/api/v1/stores/" + branch + "/status", "{\"status\":\"INACTIVE\"}").andExpect(status().isOk());
        request("PATCH", "/api/v1/employees/" + employee + "/status", "{\"status\":\"ACTIVE\"}").andExpect(status().isBadRequest());
        request("POST", "/api/v1/employees", body.replace("E001", "E002").replace("employee@test", "employee2@test")).andExpect(status().isBadRequest());
    }

    @Test
    void inactiveAccountsAndRevokedPermissionsCannotAccess() throws Exception {
        jdbc.update("UPDATE employees SET status='SUSPENDED' WHERE id=?", employeeId);
        entityManager.clear();
        request("GET", "/api/v1/stores", null).andExpect(status().isUnauthorized());
        jdbc.update("UPDATE employees SET status='ACTIVE' WHERE id=?", employeeId);
        jdbc.update("UPDATE stores SET status='INACTIVE' WHERE id=?", storeId);
        entityManager.clear();
        request("GET", "/api/v1/stores", null).andExpect(status().isUnauthorized());
        jdbc.update("UPDATE stores SET status='ACTIVE' WHERE id=?", storeId);
        entityManager.clear();
        Long view = jdbc.queryForObject("SELECT id FROM permissions WHERE permission_code='STORE_VIEW'", Long.class);
        request("DELETE", "/api/v1/permissions/" + view, null).andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();
        request("GET", "/api/v1/stores", null).andExpect(status().isForbidden());
    }

    @Test
    void invalidRequestsAndUniqueness() throws Exception {
        request("GET", "/api/v1/employees?page=-1", null).andExpect(status().isBadRequest());
        request("GET", "/api/v1/stores?size=101", null).andExpect(status().isBadRequest());
        request("GET", "/api/v1/roles/999999", null).andExpect(status().isNotFound());
        request("POST", "/api/v1/roles", "{\"name\":\"admin\"}").andExpect(status().isConflict());
        request("POST", "/api/v1/permissions", "{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(false));
        request("PATCH", "/api/v1/stores/" + storeId + "/status", "{\"status\":\"INVALID\"}").andExpect(status().isBadRequest());
        request("PUT", "/api/v1/employees/" + employeeId + "/roles", "{\"roleIds\":[999999]}").andExpect(status().isNotFound());
        request("PUT", "/api/v1/employees/" + employeeId + "/roles", "{\"roleIds\":null}").andExpect(status().isBadRequest());
    }
}
