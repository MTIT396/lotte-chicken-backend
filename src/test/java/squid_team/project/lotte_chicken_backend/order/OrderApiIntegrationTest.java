package squid_team.project.lotte_chicken_backend.order;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import squid_team.project.lotte_chicken_backend.util.JwtUtil;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "POS_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${POS_TEST_DB_URL}",
        "spring.datasource.username=${POS_TEST_DB_USER:postgres}",
        "spring.datasource.password=${POS_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=validate", "spring.jpa.open-in-view=false",
        "spring.flyway.enabled=true", "spring.jpa.show-sql=false", "logging.level.FILTER-JWT=OFF"
})
@Transactional
class OrderApiIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    JwtUtil jwt;
    @Autowired
    jakarta.persistence.EntityManager em;
    MockMvc mvc;
    String token;
    Long store, employee, category, item, recipe, ingredient, batch;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        store = jdbc.queryForObject("INSERT INTO stores(id,store_code,name,address) VALUES (-2001,'POS-TEST','POS Test','Test address') RETURNING id", Long.class);
        employee = jdbc.queryForObject("INSERT INTO employees(store_id,employee_code,full_name,email,password,status) VALUES (?,'POS-TEST','POS Test','pos@example.test','unused','ACTIVE') RETURNING id", Long.class, store);
        jdbc.update("INSERT INTO employee_roles(employee_id,role_id) SELECT ?,id FROM roles WHERE name='ADMIN'", employee);
        token = jwt.generateToken("pos@example.test", 60000L);
        category = jdbc.queryForObject("INSERT INTO menu_categories(name) VALUES ('POS Chicken') RETURNING id", Long.class);
        item = jdbc.queryForObject("INSERT INTO menu_items(category_id,item_code,name) VALUES (?,'POS-CHICKEN','Chicken') RETURNING id", Long.class, category);
        jdbc.update("INSERT INTO store_menu_items(store_id,menu_item_id,selling_price,is_available) VALUES (?,?,35000.50,true)", store, item);
        Long unit = jdbc.queryForObject("INSERT INTO units(unit_code,name,unit_type) VALUES ('POS-KG','kg','WEIGHT') RETURNING id", Long.class);
        ingredient = jdbc.queryForObject("INSERT INTO ingredients(ingredient_code,name,base_unit_id) VALUES ('POS-RAW','Raw chicken',?) RETURNING id", Long.class, unit);
        recipe = jdbc.queryForObject("INSERT INTO recipes(menu_item_id,version,status) VALUES (?,1,'ACTIVE') RETURNING id", Long.class, item);
        jdbc.update("INSERT INTO recipe_items(recipe_id,ingredient_id,quantity_required) VALUES (?,?,0.250)", recipe, ingredient);
        batch = jdbc.queryForObject("INSERT INTO inventory_batches(store_id,ingredient_id,batch_code,received_quantity,remaining_quantity,unit_cost,received_at) VALUES (?,?,'POS-BATCH',10,10,1000,CURRENT_TIMESTAMP) RETURNING id", Long.class, store, ingredient);
    }

    ResultActions call(String method, String path, String body) throws Exception {
        var request = request(org.springframework.http.HttpMethod.valueOf(method), "/api/v1" + path)
                .header("Authorization", "Bearer " + token);
        if (body != null) request.contentType("application/json").content(body);
        return mvc.perform(request);
    }

    Long createOrder() throws Exception {
        call("POST", "/orders", "{\"items\":[{\"menuItemId\":" + item + ",\"quantity\":2,\"discountAmount\":1000}],\"discountAmount\":500}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.totalAmount").value(68501.00));
        return jdbc.queryForObject("SELECT max(id) FROM orders WHERE store_id=?", Long.class, store);
    }

    Long pay(Long order) throws Exception {
        call("POST", "/orders/" + order + "/confirm", null).andExpect(status().isOk());
        call("POST", "/orders/" + order + "/pay", "{\"cashReceived\":100000}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PAID"));
        return jdbc.queryForObject("SELECT t.id FROM preparation_tasks t JOIN order_items i ON i.id=t.order_item_id WHERE i.order_id=?", Long.class, order);
    }

    @Test
    void fullSaleSnapshotsAndIdempotentKitchenConsumption() throws Exception {
        call("GET", "/pos/menu", null).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].sellingPrice").value(35000.50));
        Long order = createOrder();
        call("GET", "/kitchen/tasks", null).andExpect(jsonPath("$.data.total_elements").value(0));
        Long task = pay(order);
        em.flush();
        em.clear();
        jdbc.update("UPDATE menu_items SET name='Renamed' WHERE id=?", item);
        jdbc.update("UPDATE store_menu_items SET selling_price=1 WHERE store_id=?", store);
        jdbc.update("UPDATE recipe_items SET quantity_required=9 WHERE recipe_id=?", recipe);
        call("POST", "/orders/" + order + "/pay", "{\"cashReceived\":100000}").andExpect(status().isOk());
        call("GET", "/kitchen/tasks", null).andExpect(jsonPath("$.data.total_elements").value(1));
        call("GET", "/orders/" + order + "/receipt", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.changeAmount").value(31499.00))
                .andExpect(jsonPath("$.data.order.items[0].itemName").value("Chicken"));
        call("PATCH", "/kitchen/tasks/" + task + "/start", null).andExpect(status().isOk());
        call("PATCH", "/kitchen/tasks/" + task + "/start", null).andExpect(status().isOk());
        assertEquals(0, new java.math.BigDecimal("9.500").compareTo(jdbc.queryForObject("SELECT remaining_quantity FROM inventory_batches WHERE id=?", java.math.BigDecimal.class, batch)));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM inventory_transactions WHERE transaction_code=?", Integer.class, "PREP-" + task));
        call("PATCH", "/kitchen/tasks/" + task + "/complete", null).andExpect(status().isOk());
        call("PATCH", "/kitchen/tasks/" + task + "/complete", null).andExpect(status().isOk());
        call("GET", "/orders/" + order, null).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        call("GET", "/kitchen/tasks?status=COMPLETED", null).andExpect(jsonPath("$.data.total_elements").value(1));
    }

    @Test
    void itemEditingAndUnpaidCancellation() throws Exception {
        Long order = createOrder();
        Long line = jdbc.queryForObject("SELECT id FROM order_items WHERE order_id=?", Long.class, order);
        call("POST", "/orders/" + order + "/confirm", null).andExpect(status().isOk());
        call("PUT", "/orders/" + order + "/items/" + line, "{\"quantity\":3}").andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.totalAmount").value(103501.50));
        call("POST", "/orders/" + order + "/items", "{\"menuItemId\":" + item + ",\"quantity\":1}").andExpect(status().isOk());
        call("DELETE", "/orders/" + order + "/items/" + line, null).andExpect(status().isOk());
        call("POST", "/orders/" + order + "/cancel", "{\"reason\":\"Customer request\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("CANCELLED"));
        call("GET", "/orders?status=CANCELLED&size=1", null).andExpect(jsonPath("$.data.total_elements").value(1));
    }

    @Test
    void insufficientStockRollsBackAndDoesNotStartCooking() throws Exception {
        Long order = createOrder();
        Long task = pay(order);
        em.flush();
        em.clear();
        jdbc.update("UPDATE inventory_batches SET remaining_quantity=0.100 WHERE id=?", batch);
        call("PATCH", "/kitchen/tasks/" + task + "/start", null).andExpect(status().isConflict());
        assertEquals("QUEUED", jdbc.queryForObject("SELECT status::text FROM preparation_tasks WHERE id=?", String.class, task));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM inventory_transactions WHERE transaction_code=?", Integer.class, "PREP-" + task));
    }

    @Test
    void permissionAndStoreBoundaries() throws Exception {
        Long order = createOrder();
        Long task = pay(order);
        em.flush();
        em.clear();
        Long other = jdbc.queryForObject("INSERT INTO stores(id,store_code,name,address) VALUES (-2002,'POS-OTHER','Other','Other') RETURNING id", Long.class);
        jdbc.update("UPDATE employees SET store_id=? WHERE id=?", other, employee);
        call("GET", "/orders/" + order, null).andExpect(status().isNotFound());
        call("PATCH", "/kitchen/tasks/" + task + "/start", null).andExpect(status().isNotFound());
    }

    @Test
    void revokedPermissionIsForbidden() throws Exception {
        jdbc.update("DELETE FROM employee_roles WHERE employee_id=?", employee);
        call("GET", "/orders", null).andExpect(status().isForbidden());
    }

    @Test
    void validationAndUnpaidReceipt() throws Exception {
        call("POST", "/orders", "{\"items\":[null]}").andExpect(status().isBadRequest());
        call("POST", "/orders", "{\"items\":[{\"menuItemId\":" + item + ",\"quantity\":0}]}").andExpect(status().isBadRequest());
        call("GET", "/orders?size=101", null).andExpect(status().isBadRequest());
        Long order = createOrder();
        call("GET", "/orders/" + order + "/receipt", null).andExpect(status().isBadRequest());
    }

    @Test
    void paidOrderRejectsItemChangesAndCancellation() throws Exception {
        Long order = createOrder();
        pay(order);
        Long line = jdbc.queryForObject("SELECT id FROM order_items WHERE order_id=?", Long.class, order);
        call("DELETE", "/orders/" + order + "/items/" + line, null).andExpect(status().isConflict());
    }

    @Test
    void paidOrderCannotBeCancelled() throws Exception {
        Long order = createOrder();
        pay(order);
        call("POST", "/orders/" + order + "/cancel", "{\"reason\":\"Customer request\"}").andExpect(status().isConflict());
    }

    @Test
    void inactiveEmployeeCannotAccessPos() throws Exception {
        jdbc.update("UPDATE employees SET status='SUSPENDED' WHERE id=?", employee);
        call("GET", "/pos/menu", null).andExpect(status().isUnauthorized());
    }
}
