package squid_team.project.lotte_chicken_backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Map;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI lotteOpenApi() {
        var error = new Schema<>().type("object")
                .addProperty("message", new Schema<>().type("string"))
                .addProperty("code", new Schema<>().type("string"))
                .addProperty("status", new Schema<>().type("boolean").example(false))
                .addProperty("data", new Schema<>().type("object")
                        .addProperty("error_message", new Schema<>().type("string")));
        var components = new Components().addSchemas("ApiError", error)
                .addSecuritySchemes("bearerAuth", new SecurityScheme().type(SecurityScheme.Type.HTTP)
                        .scheme("bearer").bearerFormat("JWT")
                        .description("Đăng nhập POST /api/v1/auth/sign-in, sao chép data.access_token và dán token vào đây (không thêm Bearer)."));
        Map.of("400", "Tham số hoặc nội dung request không hợp lệ",
                        "401", "Chưa xác thực hoặc JWT không hợp lệ/hết hạn",
                        "403", "Không có quyền thực hiện thao tác",
                        "404", "Không tìm thấy dữ liệu",
                        "409", "Dữ liệu trùng, ràng buộc hoặc xung đột nghiệp vụ")
                .forEach((code, description) -> components.addResponses("Error" + code,
                        new ApiResponse().description(description).content(new Content().addMediaType("application/json",
                                new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiError"))))));
        return new OpenAPI().info(new Info().title("Lotte Chicken Backend API").version("v1")
                        .description("""
                                API quản lý chi nhánh, nhân viên, vai trò/quyền, menu, công thức, nhà cung cấp,
                                nhập hàng, tồn kho, POS, đơn hàng và bếp.
                                
                                Xác thực JWT Bearer. Đăng nhập để lấy data.access_token rồi nhấn Authorize.
                                Các API refresh/logout dùng cookie HttpOnly refresh_token do đăng nhập thiết lập;
                                cookie Secure cần HTTPS khi thử trên trình duyệt. Logout vẫn yêu cầu JWT theo SecurityConfig hiện tại.
                                Response được bọc bởi message, code, status và data. Các lỗi dùng data.error_message.
                                Phân trang dùng page/size theo giá trị mặc định của từng endpoint;
                                data.current_page trong response bắt đầu từ 0. ID trong ví dụ cần thay bằng ID thực.
                                """))
                .components(components).addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public OperationCustomizer commonApiDocumentation() {
        return (operation, handlerMethod) -> {
            if (handlerMethod.getBeanType().getPackageName().endsWith(".order")
                    || handlerMethod.getBeanType().getPackageName().endsWith(".payment"))
                operation.getResponses().putIfAbsent("403", new ApiResponse().$ref("#/components/responses/Error403"));
            operation.getResponses().putIfAbsent("400", new ApiResponse().$ref("#/components/responses/Error400"));
            operation.getResponses().putIfAbsent("401", new ApiResponse().$ref("#/components/responses/Error401"));
            operation.getResponses().putIfAbsent("404", new ApiResponse().$ref("#/components/responses/Error404"));
            operation.getResponses().putIfAbsent("409", new ApiResponse().$ref("#/components/responses/Error409"));
            if (operation.getParameters() != null) operation.getParameters().forEach(parameter -> {
                if ("page".equals(parameter.getName()) && parameter.getSchema() != null && parameter.getSchema().getDefault() != null) {
                    var schema = parameter.getSchema();
                    var first = new BigDecimal(schema.getDefault().toString());
                    schema.setMinimum(first);
                    parameter.setDescription("Trang yêu cầu, bắt đầu từ " + first.toPlainString()
                            + ". data.current_page trong response bắt đầu từ 0.");
                }
                if ("size".equals(parameter.getName()) && parameter.getSchema() != null) {
                    parameter.getSchema().setMinimum(BigDecimal.ONE);
                    parameter.getSchema().setMaximum(new BigDecimal("100"));
                    parameter.setDescription("Số bản ghi mỗi trang, từ 1 đến 100.");
                }
            });
            return operation;
        };
    }
}

