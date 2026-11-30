package squid_team.project.lotte_chicken_backend.controller.process.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;
import squid_team.project.lotte_chicken_backend.controller.dto.payment.PaymentRequests.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.PaymentService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import static squid_team.project.lotte_chicken_backend.controller.process.payment.PaymentResponses.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payment-methods")
@Tag(name = "18. Phương thức thanh toán", description = "Danh mục dùng chung. Chỉ CASH có bộ xử lý tiền mặt; phương thức khác cần tích hợp trước khi thu tiền.")
public class PaymentMethodController {
    private final PaymentService service;

    @GetMapping
    @Operation(summary = "Danh sách phương thức thanh toán", description = "PAYMENT_METHOD_VIEW. Không truyền status để lấy tất cả, gồm INACTIVE.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.PaymentMethods.class)))
    public ResponseApi<?> list(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                               @RequestParam(required = false) GeneralStatus status) {
        return ok(service.methods(actorId(actor), status));
    }

    @PostMapping
    @Operation(summary = "Tạo phương thức thanh toán", description = "PAYMENT_METHOD_MANAGE. Mã được chuẩn hóa uppercase; không thay đổi mã sau khi tạo.")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.PaymentMethod.class)))
    public ResponseEntity<ResponseApi<?>> create(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                                 @Valid @RequestBody CreateMethod request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.createMethod(actorId(actor), request.code(), request.name())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Đổi tên hoặc trạng thái phương thức", description = "PAYMENT_METHOD_MANAGE. Không xóa lịch sử. INACTIVE chặn thu tiền mới; vẫn cho hoàn tiền CASH đã thu.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.PaymentMethod.class)))
    public ResponseApi<?> update(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                 @Valid @RequestBody UpdateMethod request) {
        return ok(service.updateMethod(actorId(actor), id, request.name(), request.status()));
    }
}
