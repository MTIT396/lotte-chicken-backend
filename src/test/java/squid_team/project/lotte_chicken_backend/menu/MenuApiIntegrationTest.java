package squid_team.project.lotte_chicken_backend.menu;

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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Uses a dedicated opt-in database and the same ddl-auto setting as the current application.
 */
@EnabledIfEnvironmentVariable(named = "MENU_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${MENU_TEST_DB_URL}",
        "spring.datasource.username=${MENU_TEST_DB_USER:menu_test}",
        "spring.datasource.password=${MENU_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.jpa.open-in-view=false",
        "spring.jpa.show-sql=false",
        "spring.flyway.enabled=true",
        "logging.level.FILTER-JWT=OFF"
})
@Transactional
class MenuApiIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    JwtUtil jwt;
    MockMvc mvc;
    Long store, category, item;
    String token;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        store = jdbc.queryForObject("INSERT INTO stores(id,store_code,name,address) VALUES (-1001,'MENU-TEST','Menu Test','Test') RETURNING id", Long.class);
        jdbc.update("INSERT INTO employees(store_id,employee_code,full_name,email,password,status) VALUES (?,'MENU-TEST','Menu Test','menu-test@example.test','unused','ACTIVE')", store);
        token = jwt.generateToken("menu-test@example.test", 60000L);
        category = jdbc.queryForObject("INSERT INTO menu_categories(name) VALUES ('Chicken') RETURNING id", Long.class);
        item = jdbc.queryForObject("INSERT INTO menu_items(category_id,item_code,name) VALUES (?,'CHICKEN','Chicken') RETURNING id", Long.class, category);
    }

    ResultActions call(String method, String path, String json) throws Exception {
        var request = request(org.springframework.http.HttpMethod.valueOf(method), "/api/v1" + path)
                .header("Authorization", "Bearer " + token);
        if (json != null) request.contentType("application/json").content(json);
        return mvc.perform(request);
    }

    void configure(boolean available) {
        jdbc.update("INSERT INTO store_menu_items(store_id,menu_item_id,selling_price,is_available) VALUES (?,?,35000,?)", store, item, available);
    }

    @Test
    void categoryLifecycleAndPagination() throws Exception {
        call("POST", "/menu-categories", "{\"name\":\"  Drinks  \",\"description\":\"Cold\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.name").value("Drinks"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
        call("PUT", "/menu-categories/" + category, "{\"description\":\"Updated\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Chicken"));
        call("GET", "/menu-categories?keyword=chick&status=ACTIVE&page=0&size=1", null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.total_elements").value(1))
                .andExpect(jsonPath("$.data.current_page").value(0));
        call("GET", "/menu-categories/" + category, null).andExpect(status().isOk());
        call("DELETE", "/menu-categories/" + category, null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM menu_items WHERE id=?", Integer.class, item));
    }

    @Test
    void itemLifecycleDuplicateAndFilters() throws Exception {
        String body = "{\"categoryId\":" + category + ",\"itemCode\":\"burger\",\"name\":\" Burger \"}";
        call("POST", "/menu-items", body).andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.itemCode").value("BURGER")).andExpect(jsonPath("$.data.name").value("Burger"));
        call("POST", "/menu-items", body.replace("burger", "BURGER")).andExpect(status().isConflict());
        call("PUT", "/menu-items/" + item, "{\"name\":\"Fried Chicken\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.itemCode").value("CHICKEN"));
        call("PUT", "/menu-items/" + item, "{\"itemCode\":\"burger\"}").andExpect(status().isConflict());
        call("GET", "/menu-items?categoryId=" + category + "&keyword=Fried&status=ACTIVE&size=1", null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].categoryName").value("Chicken"))
                .andExpect(jsonPath("$.data.total_elements").value(1));
        call("PATCH", "/menu-items/" + item + "/status", "{\"status\":\"INACTIVE\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        call("PATCH", "/menu-items/" + item + "/status", "{\"status\":\"ACTIVE\"}").andExpect(status().isOk());
    }

    @Test
    void storeMenuUpsertAndAvailabilityAliases() throws Exception {
        String path = "/stores/" + store + "/menu";
        call("PUT", path + "/" + item, "{\"sellingPrice\":35000.50,\"isAvailable\":true}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.sellingPrice").value(35000.50))
                .andExpect(jsonPath("$.data.isAvailable").value(true)).andExpect(jsonPath("$.data.available").value(true));
        call("PUT", path + "/" + item, "{\"sellingPrice\":40000,\"isAvailable\":true}").andExpect(status().isOk());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM store_menu_items WHERE store_id=?", Integer.class, store));
        call("GET", path + "?available=true", null).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        call("GET", path + "/available", null).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].itemCode").value("CHICKEN"));
        call("GET", path + "?available=false", null).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        call("PUT", path + "/" + item, "{\"sellingPrice\":40000,\"isAvailable\":false}").andExpect(status().isOk());
        call("GET", path + "?available=false", null).andExpect(jsonPath("$.data.length()").value(1));
        call("GET", path + "/available", null).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void disabledCategoryRemovesItemsFromPosWithoutDeletingConfiguration() throws Exception {
        configure(true);
        call("DELETE", "/menu-categories/" + category, null).andExpect(status().isOk());
        String path = "/stores/" + store + "/menu";
        call("GET", path + "/available", null).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        call("GET", path, null).andExpect(jsonPath("$.data[0].isAvailable").value(true))
                .andExpect(jsonPath("$.data[0].available").value(false));
        call("PUT", path + "/" + item, "{\"sellingPrice\":100,\"isAvailable\":true}").andExpect(status().isBadRequest());
        call("PATCH", "/menu-items/" + item + "/status", "{\"status\":\"ACTIVE\"}").andExpect(status().isBadRequest());
        call("POST", "/menu-items", "{\"categoryId\":" + category + ",\"itemCode\":\"NEW\",\"name\":\"New\"}").andExpect(status().isBadRequest());
    }

    @Test
    void inactiveItemAndStoreAreNotAvailable() throws Exception {
        configure(true);
        call("PATCH", "/menu-items/" + item + "/status", "{\"status\":\"INACTIVE\"}").andExpect(status().isOk());
        call("GET", "/stores/" + store + "/menu/available", null).andExpect(jsonPath("$.data").isEmpty());
        jdbc.update("UPDATE menu_items SET status='ACTIVE' WHERE id=?", item);
        jdbc.update("UPDATE stores SET status='INACTIVE' WHERE id=?", store);
        call("GET", "/stores/" + store + "/menu?available=false", null).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        call("GET", "/stores/" + store + "/menu/available", null).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void recipeUsesHighestEffectiveActiveVersionWithBaseUnitQuantities() throws Exception {
        Long unit = jdbc.queryForObject("INSERT INTO units(unit_code,name,unit_type) VALUES ('G','Gram','WEIGHT') RETURNING id", Long.class);
        Long ingredient = jdbc.queryForObject("INSERT INTO ingredients(ingredient_code,name,base_unit_id) VALUES ('MEAT','Chicken meat',?) RETURNING id", Long.class, unit);
        jdbc.update("INSERT INTO recipes(menu_item_id,version,status) VALUES (?,1,'ACTIVE')", item);
        Long recipe = jdbc.queryForObject("INSERT INTO recipes(menu_item_id,version,status,effective_from,effective_to) VALUES (?,2,'ACTIVE',CURRENT_TIMESTAMP - interval '1 day',CURRENT_TIMESTAMP + interval '1 day') RETURNING id", Long.class, item);
        jdbc.update("INSERT INTO recipe_items(recipe_id,ingredient_id,quantity_required,note) VALUES (?,?,125.500,'Fresh')", recipe, ingredient);
        jdbc.update("INSERT INTO recipes(menu_item_id,version,status,effective_from) VALUES (?,3,'ACTIVE',CURRENT_TIMESTAMP + interval '1 day')", item);
        jdbc.update("INSERT INTO recipes(menu_item_id,version,status,effective_to) VALUES (?,4,'ACTIVE',CURRENT_TIMESTAMP - interval '1 day')", item);
        jdbc.update("INSERT INTO recipes(menu_item_id,version,status) VALUES (?,5,'DRAFT'),(?,6,'INACTIVE')", item, item);
        call("GET", "/menu-items/" + item + "/recipe", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value(2)).andExpect(jsonPath("$.data.items[0].ingredientName").value("Chicken meat"))
                .andExpect(jsonPath("$.data.items[0].quantityRequired").value(125.500))
                .andExpect(jsonPath("$.data.items[0].unitCode").value("G"));
    }

    @Test
    void missingResourcesAndRecipesReturn404() throws Exception {
        for (String path : new String[]{"/menu-categories/999999", "/menu-items/999999", "/stores/999999/menu",
                "/menu-items/" + item + "/recipe", "/menu-items/999999/recipe"})
            call("GET", path, null).andExpect(status().isNotFound());
        call("PUT", "/stores/" + store + "/menu/999999", "{\"sellingPrice\":1,\"isAvailable\":true}").andExpect(status().isNotFound());
        call("POST", "/menu-items", "{\"categoryId\":999999,\"itemCode\":\"NEW\",\"name\":\"New\"}").andExpect(status().isNotFound());
    }

    @Test
    void invalidPayloadsAndPaginationReturn400() throws Exception {
        call("POST", "/menu-categories", "{\"name\":\" \"}").andExpect(status().isBadRequest());
        call("POST", "/menu-items", "{}").andExpect(status().isBadRequest());
        call("PUT", "/menu-categories/" + category, "{}").andExpect(status().isBadRequest());
        call("PUT", "/menu-items/" + item, "{}").andExpect(status().isBadRequest());
        call("PATCH", "/menu-items/" + item + "/status", "{\"status\":\"INVALID\"}").andExpect(status().isBadRequest());
        call("GET", "/menu-items?page=-1", null).andExpect(status().isBadRequest());
        call("GET", "/menu-categories?size=101", null).andExpect(status().isBadRequest());
        for (String json : new String[]{"{}", "{\"sellingPrice\":-1,\"isAvailable\":true}",
                "{\"sellingPrice\":1.001,\"isAvailable\":true}", "{\"sellingPrice\":10000000000,\"isAvailable\":true}",
                "{\"sellingPrice\":1}", "{\"sellingPrice\":1,\"isAvailable\":null}"})
            call("PUT", "/stores/" + store + "/menu/" + item, json).andExpect(status().isBadRequest());
    }

    @Test
    void menuRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/menu-items")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/menu-categories")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/stores/" + store + "/menu")).andExpect(status().isUnauthorized());
    }
}

