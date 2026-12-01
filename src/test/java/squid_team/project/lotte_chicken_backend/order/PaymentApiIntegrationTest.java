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
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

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
class PaymentApiIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    JwtUtil jwt;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    jakarta.persistence.EntityManager em;
    MockMvc mvc;
    String token;
    Long store, employee, item, method;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        store = jdbc.queryForObject("INSERT INTO stores(id,store_code,name,address) VALUES (-3001,'PAY-TEST','Payment Test','Test') RETURNING id", Long.class);
        employee = jdbc.queryForObject("INSERT INTO employees(store_id,employee_code,full_name,email,password,status) VALUES (?,'PAY-TEST','Payment Test','pay@example.test','unused','ACTIVE') RETURNING id", Long.class, store);
        jdbc.update("INSERT INTO employee_roles(employee_id,role_id) SELECT ?,id FROM roles WHERE name='ADMIN'", employee);
        token = jwt.generateToken("pay@example.test", 60000L);
        method = jdbc.queryForObject("SELECT id FROM payment_methods WHERE code='CASH'", Long.class);
        Long category = jdbc.queryForObject("INSERT INTO menu_categories(name) VALUES ('Payment Chicken') RETURNING id", Long.class);
        item = jdbc.queryForObject("INSERT INTO menu_items(category_id,item_code,name) VALUES (?,'PAY-CHICKEN','Chicken') RETURNING id", Long.class, category);
        jdbc.update("INSERT INTO store_menu_items(store_id,menu_item_id,selling_price,is_available) VALUES (?,?,35000,true)", store, item);
        Long unit = jdbc.queryForObject("INSERT INTO units(unit_code,name,unit_type) VALUES ('PAY-KG','kg','WEIGHT') RETURNING id", Long.class);
        Long ingredient = jdbc.queryForObject("INSERT INTO ingredients(ingredient_code,name,base_unit_id) VALUES ('PAY-RAW','Raw',?) RETURNING id", Long.class, unit);
        Long recipe = jdbc.queryForObject("INSERT INTO recipes(menu_item_id,version,status) VALUES (?,1,'ACTIVE') RETURNING id", Long.class, item);
        jdbc.update("INSERT INTO recipe_items(recipe_id,ingredient_id,quantity_required) VALUES (?,?,0.25)", recipe, ingredient);
        jdbc.update("INSERT INTO inventory_batches(store_id,ingredient_id,batch_code,received_quantity,remaining_quantity,unit_cost,received_at) VALUES (?,?,'PAY-BATCH',10,10,100,CURRENT_TIMESTAMP)", store, ingredient);
    }

    ResultActions call(String verb, String path, String body, String key) throws Exception {
        var request = request(org.springframework.http.HttpMethod.valueOf(verb), "/api/v1" + path)
                .header("Authorization", "Bearer " + token);
        if (body != null) request.contentType("application/json").content(body);
        if (key != null) request.header("Idempotency-Key", key);
        return mvc.perform(request);
    }

    long id(ResultActions response) throws Exception {
        return mapper.readTree(response.andReturn().getResponse().getContentAsString()).path("data").path("id").asLong();
    }

    long order() throws Exception {
        long id = id(call("POST", "/orders", "{\"items\":[{\"menuItemId\":" + item + ",\"quantity\":2}]}", null).andExpect(status().isCreated()));
        call("POST", "/orders/" + id + "/confirm", null, null).andExpect(status().isOk());
        return id;
    }

    String paymentBody(long order) {
        return "{\"orderId\":" + order + ",\"paymentMethodId\":" + method + ",\"cashReceived\":100000}";
    }

    long payment(long order) throws Exception {
        return id(call("POST", "/payments", paymentBody(order), "payment-1")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("PENDING")));
    }

    void collect(long payment) throws Exception {
        call("PATCH", "/payments/" + payment + "/status", "{\"status\":\"SUCCESS\"}", null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("SUCCESS"));
    }

    long refund(long payment, String amount, String key) throws Exception {
        return id(call("POST", "/refunds", "{\"paymentId\":" + payment + ",\"amount\":" + amount + ",\"reason\":\"Customer request\"}", key)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("PENDING")));
    }

    long task(long order) {
        return jdbc.queryForObject("SELECT t.id FROM preparation_tasks t JOIN order_items i ON i.id=t.order_item_id WHERE i.order_id=?", Long.class, order);
    }

    void complete(long order) throws Exception {
        long task = task(order);
        call("PATCH", "/kitchen/tasks/" + task + "/start", null, null).andExpect(status().isOk());
        call("PATCH", "/kitchen/tasks/" + task + "/complete", null, null).andExpect(status().isOk());
    }

    @Test
    void pendingDoesNotSendKitchenAndSuccessIsIdempotent() throws Exception {
        long order = order(), payment = payment(order);
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM preparation_tasks t JOIN order_items i ON i.id=t.order_item_id WHERE i.order_id=?", Integer.class, order));
        collect(payment);
        collect(payment);
        call("GET", "/payments/" + payment, null, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(70000)).andExpect(jsonPath("$.data.changeAmount").value(30000))
                .andExpect(jsonPath("$.data.refundableAmount").value(70000));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM preparation_tasks t JOIN order_items i ON i.id=t.order_item_id WHERE i.order_id=?", Integer.class, order));
        call("GET", "/payments?orderId=" + order + "&status=SUCCESS", null, null).andExpect(jsonPath("$.data.total_elements").value(1));
    }

    @Test
    void sameKeyReplaysAndDifferentPayloadIsRejected() throws Exception {
        long order = order(), payment = payment(order);
        assertEquals(payment, id(call("POST", "/payments", paymentBody(order), "payment-1").andExpect(status().isCreated())));
        call("POST", "/payments", paymentBody(order).replace("100000", "200000"), "payment-1").andExpect(status().isConflict());
    }

    @Test
    void cannotEditOrCancelOrderWithPendingPayment() throws Exception {
        long order = order();
        payment(order);
        call("POST", "/orders/" + order + "/items", "{\"menuItemId\":" + item + ",\"quantity\":1}", null).andExpect(status().isConflict());
    }

    @Test
    void failedPaymentCanBeRetriedWithNewKey() throws Exception {
        long order = order(), payment = payment(order);
        call("PATCH", "/payments/" + payment + "/status", "{\"status\":\"FAILED\",\"note\":\"Customer did not pay\"}", null).andExpect(status().isOk());
        long retry = id(call("POST", "/payments", paymentBody(order), "payment-2").andExpect(status().isCreated()));
        assertNotEquals(payment, retry);
        collect(retry);
    }

    @Test
    void cancelledPaymentCannotBecomeSuccess() throws Exception {
        long payment = payment(order());
        call("PATCH", "/payments/" + payment + "/status", "{\"status\":\"CANCELLED\",\"note\":\"Cancelled\"}", null).andExpect(status().isOk());
        call("PATCH", "/payments/" + payment + "/status", "{\"status\":\"SUCCESS\"}", null).andExpect(status().isConflict());
    }

    @Test
    void legacyCheckoutWritesLedgerAndDoesNotDoubleCollect() throws Exception {
        long order = order();
        for (int i = 0; i < 2; i++)
            call("POST", "/orders/" + order + "/pay", "{\"cashReceived\":100000}", null).andExpect(status().isOk());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM payments WHERE order_id=? AND status='SUCCESS'", Integer.class, order));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM preparation_tasks t JOIN order_items i ON i.id=t.order_item_id WHERE i.order_id=?", Integer.class, order));
    }

    @Test
    void refundBeforeKitchenCancelsTasksAndRetainsGrossPayment() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        long refund = refund(payment, "70000", "refund-1");
        String success = "{\"status\":\"SUCCESS\"}";
        call("PATCH", "/refunds/" + refund + "/status", success, null).andExpect(status().isOk());
        call("PATCH", "/refunds/" + refund + "/status", success, null).andExpect(status().isOk());
        call("GET", "/orders/" + order, null, null).andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.paidAmount").value(70000)).andExpect(jsonPath("$.data.refundedAmount").value(70000));
        assertEquals("CANCELLED", jdbc.queryForObject("SELECT status::text FROM preparation_tasks WHERE id=?", String.class, task(order)));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM inventory_transactions WHERE reference_code=(SELECT order_code FROM orders WHERE id=?)", Integer.class, order));
        call("GET", "/payments/" + payment, null, null).andExpect(jsonPath("$.data.refundableAmount").value(0));
        call("GET", "/refunds?paymentId=" + payment + "&status=SUCCESS", null, null).andExpect(jsonPath("$.data.total_elements").value(1));
        call("GET", "/refunds/" + refund, null, null).andExpect(status().isOk());
    }

    @Test
    void pendingRefundBlocksKitchen() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        refund(payment, "70000", "refund-1");
        call("PATCH", "/kitchen/tasks/" + task(order) + "/start", null, null).andExpect(status().isConflict());
    }

    @Test
    void cancellingPendingRefundReleasesKitchen() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        long refund = refund(payment, "70000", "refund-1");
        call("PATCH", "/refunds/" + refund + "/status", "{\"status\":\"CANCELLED\",\"note\":\"Customer keeps order\"}", null).andExpect(status().isOk());
        call("PATCH", "/kitchen/tasks/" + task(order) + "/start", null, null).andExpect(status().isOk());
    }

    @Test
    void partialRefundOnCompletedOrderKeepsProductionAndFinancialHistory() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        complete(order);
        long refund = refund(payment, "20000", "refund-1");
        call("PATCH", "/refunds/" + refund + "/status", "{\"status\":\"SUCCESS\"}", null).andExpect(status().isOk());
        call("GET", "/orders/" + order, null, null).andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.refundedAmount").value(20000));
        call("GET", "/payments/" + payment, null, null).andExpect(jsonPath("$.data.refundableAmount").value(50000));
        long second = refund(payment, "50000", "refund-2");
        call("PATCH", "/refunds/" + second + "/status", "{\"status\":\"SUCCESS\"}", null).andExpect(status().isOk());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM inventory_transactions WHERE reference_code=(SELECT order_code FROM orders WHERE id=?)", Integer.class, order));
        assertEquals(0, jdbc.queryForObject("SELECT remaining_quantity FROM inventory_batches WHERE store_id=?", BigDecimal.class, store).compareTo(new BigDecimal("9.500")));
    }

    @Test
    void pendingRefundsReserveMoneyAgainstOverRefund() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        complete(order);
        refund(payment, "50000", "refund-1");
        call("POST", "/refunds", "{\"paymentId\":" + payment + ",\"amount\":30000,\"reason\":\"Other\"}", "refund-2").andExpect(status().isConflict());
    }

    @Test
    void failedRefundReleasesReservationAndRetryUsesNewKey() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        complete(order);
        long refund = refund(payment, "70000", "refund-1");
        call("PATCH", "/refunds/" + refund + "/status", "{\"status\":\"FAILED\",\"note\":\"Customer absent\"}", null).andExpect(status().isOk());
        long retry = refund(payment, "70000", "refund-2");
        assertNotEquals(refund, retry);
    }

    @Test
    void refundKeyReplayDoesNotReserveTwice() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        long first = refund(payment, "70000", "refund-1");
        assertEquals(first, refund(payment, "70000", "refund-1"));
        call("GET", "/payments/" + payment, null, null).andExpect(jsonPath("$.data.pendingRefundAmount").value(70000));
    }

    @Test
    void partialRefundBeforeKitchenIsRejected() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        call("POST", "/refunds", "{\"paymentId\":" + payment + ",\"amount\":20000,\"reason\":\"Partial\"}", "refund-1").andExpect(status().isConflict());
    }

    @Test
    void refundDuringPreparationIsRejected() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        call("PATCH", "/kitchen/tasks/" + task(order) + "/start", null, null).andExpect(status().isOk());
        call("POST", "/refunds", "{\"paymentId\":" + payment + ",\"amount\":70000,\"reason\":\"Full\"}", "refund-1").andExpect(status().isConflict());
    }

    @Test
    void paymentMethodLifecycleAndUnsupportedMethods() throws Exception {
        long custom = id(call("POST", "/payment-methods", "{\"code\":\"bank\",\"name\":\"Bank\"}", null).andExpect(status().isCreated()));
        call("PUT", "/payment-methods/" + custom, "{\"name\":\"Bank Transfer\",\"status\":\"INACTIVE\"}", null).andExpect(status().isOk());
        call("GET", "/payment-methods?status=INACTIVE", null, null).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].code").value("BANK"));
        long order = order();
        call("POST", "/payments", paymentBody(order).replace("\"paymentMethodId\":" + method, "\"paymentMethodId\":" + custom), "payment-1").andExpect(status().isConflict());
    }

    @Test
    void duplicateMethodCodeIsRejected() throws Exception {
        call("POST", "/payment-methods", "{\"code\":\"cash\",\"name\":\"Duplicate\"}", null).andExpect(status().isConflict());
    }

    @Test
    void missingKeyAndInvalidAmountsReturnBadRequest() throws Exception {
        long order = order();
        call("POST", "/payments", paymentBody(order), null).andExpect(status().isBadRequest());
        call("POST", "/payments", paymentBody(order).replace("100000", "-1"), "invalid").andExpect(status().isBadRequest());
        call("POST", "/refunds", "{\"paymentId\":1,\"amount\":0,\"reason\":\"Zero\"}", "invalid").andExpect(status().isBadRequest());
    }

    @Test
    void paymentAndRefundAreScopedToAuthenticatedBranch() throws Exception {
        long order = order(), payment = payment(order);
        collect(payment);
        long refund = refund(payment, "70000", "refund-1");
        em.flush();
        em.clear();
        jdbc.update("INSERT INTO stores(id,store_code,name,address) VALUES (-3002,'PAY-OTHER','Other','Other')");
        jdbc.update("UPDATE employees SET store_id=-3002 WHERE id=?", employee);
        call("GET", "/payments/" + payment, null, null).andExpect(status().isNotFound());
        call("GET", "/refunds/" + refund, null, null).andExpect(status().isNotFound());
        call("PATCH", "/refunds/" + refund + "/status", "{\"status\":\"SUCCESS\"}", null).andExpect(status().isNotFound());
    }

    @Test
    void missingPermissionIsForbidden() throws Exception {
        jdbc.update("DELETE FROM employee_roles WHERE employee_id=?", employee);
        call("GET", "/payments", null, null).andExpect(status().isForbidden());
        call("GET", "/refunds", null, null).andExpect(status().isForbidden());
    }
}
