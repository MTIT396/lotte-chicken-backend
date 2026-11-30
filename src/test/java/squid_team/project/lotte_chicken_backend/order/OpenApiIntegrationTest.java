package squid_team.project.lotte_chicken_backend.order;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "POS_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {
        "spring.datasource.url=${POS_TEST_DB_URL}",
        "spring.datasource.username=${POS_TEST_DB_USER:postgres}",
        "spring.datasource.password=${POS_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=validate", "spring.jpa.open-in-view=false",
        "spring.flyway.enabled=true", "spring.jpa.show-sql=false", "logging.level.FILTER-JWT=OFF"
})
class OpenApiIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    ObjectMapper mapper;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void everyMappedApiHasDocumentationAndConcreteSuccessSchema() throws Exception {
        var body = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var document = mapper.readTree(body);
        Files.writeString(Path.of("target", "openapi.json"), body);
        var paths = document.path("paths");
        var mappings = context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
        int count = 0;
        for (var entry : mappings.getHandlerMethods().entrySet()) {
            if (!entry.getValue().getBeanType().getPackageName().contains(".controller.process")) continue;
            for (var path : entry.getKey().getPatternValues()) {
                for (var method : entry.getKey().getMethodsCondition().getMethods()) {
                    String label = method + " " + path;
                    var operation = paths.path(path).path(method.name().toLowerCase(java.util.Locale.ROOT));
                    assertFalse(operation.isMissingNode(), label);
                    assertFalse(operation.path("summary").asText().isBlank(), label);
                    assertFalse(operation.path("tags").isEmpty(), label);
                    var responses = operation.path("responses");
                    var success = responses.has("201") ? responses.path("201") : responses.path("200");
                    var envelope = resolve(document, success.path("content").path("application/json").path("schema"));
                    assertTrue(envelope.path("properties").has("status"), label + " response envelope");
                    if (!entry.getValue().getMethod().getName().equals("deleteEmployee")) {
                        var data = resolve(document, envelope.path("properties").path("data"));
                        assertTrue(data.has("properties") || data.has("items"), label + " concrete data schema: " + data);
                    }
                    count++;
                }
            }
        }
        assertTrue(count > 60, "Expected all modules, found " + count);
        assertEquals("bearer", document.at("/components/securitySchemes/bearerAuth/scheme").asText());
        assertTrue(document.at("/components/schemas/OrderItemData/properties/unitPrice").isObject());
        assertTrue(document.at("/components/schemas/PurchaseOrderItemData/properties/unitCost").isObject());
        assertTrue(paths.path("/api/v1/auth/sign-in").path("post").path("security").isEmpty());
        assertTrue(paths.path("/api/v1/auth/refresh").path("post").path("security").isEmpty());
        assertFalse(document.path("security").isEmpty());
        assertFalse(document.path("components").path("schemas").has("EmployeeDto"), "JWT principal must not leak into request schemas");
        Files.writeString(Path.of("target", "openapi.json"), body);
        Files.writeString(Path.of("target", "openapi-coverage.txt"), "Documented operations: " + count);
    }

    @Test
    void swaggerUiAndSpecArePublicButBusinessEndpointsStillRequireJwt() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/swagger-ui/swagger-initializer.js")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs.yaml")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs").header("Authorization", "Bearer invalid"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/employees")).andExpect(status().isUnauthorized());
        mvc.perform(get("/v3/api-docs-private")).andExpect(status().isUnauthorized());
    }

    private JsonNode resolve(JsonNode document, JsonNode schema) {
        if (schema.has("$ref")) return document.at(schema.path("$ref").asText().substring(1));
        return schema;
    }
}

