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
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;
import squid_team.project.lotte_chicken_backend.controller.dto.payment.PaymentRequests.*;
import squid_team.project.lotte_chicken_backend.repository.model.payment.PaymentStatus;
import squid_team.project.lotte_chicken_backend.service.PaymentService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import static squid_team.project.lotte_chicken_backend.controller.process.payment.PaymentResponses.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
@Tag(name = "19. Thanh toán", description = "Thu tiền mặt toàn bộ đơn. PENDING → SUCCESS/FAILED/CANCELLED, không sửa trạng thái đã kết thúc. Chỉ dữ liệu cùng chi nhánh JWT.")
public class PaymentController {
    private final PaymentService service;

    @PostMapping
    @Operation(summary = "Tạo yêu cầu thanh toán", description = "PAYMENT_CREATE. Đơn PENDING_PAYMENT; amount do server tính. Idempotency-Key bắt buộc, tối đa 100 ký tự, dùng lại chỉ khi cùng nội dung. Tạo PENDING, chưa thu tiền/gửi bếp.")
    @ApiResponse(responseCode = "201", description = "Thành công hoặc trả lại yêu cầu cùng key", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Payment.class)))
    public ResponseEntity<ResponseApi<?>> create(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                                 @RequestHeader("Idempotency-Key") String key,
                                                 @Valid @RequestBody CreatePayment request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(actorId(actor), request.orderId(),
                request.paymentMethodId(), request.cashReceived(), key)));
    }

    @GetMapping
    @Operation(summary = "Danh sách thanh toán", description = "PAYMENT_VIEW. Lọc orderId/status trong chi nhánh JWT, mới nhất trước.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Payments.class)))
    public ResponseApi<?> list(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                               @RequestParam(required = false) Long orderId, @RequestParam(required = false) PaymentStatus status,
                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ok(page(service.list(actorId(actor), orderId, status, Pagination.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết thanh toán", description = "PAYMENT_VIEW. Gồm tiền đã hoàn, đang chờ hoàn và số tiền còn có thể yêu cầu hoàn, trước áp dụng chính sách trạng thái đơn.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Payment.class)))
    public ResponseApi<?> get(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor) {
        return ok(service.get(actorId(actor), id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Xác nhận hoặc kết thúc lần thu tiền mặt", description = "PAYMENT_PROCESS. SUCCESS là xác nhận nhân viên đã nhận tiền mặt; tự cập nhật đơn và tạo bếp trong cùng transaction. FAILED/CANCELLED bắt buộc note. Không dùng để xác nhận thanh toán ngân hàng/cổng điện tử.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Payment.class)))
    public ResponseApi<?> process(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                  @Valid @RequestBody ProcessPayment request) {
        return ok(service.process(actorId(actor), id, request.status(), request.note()));
    }
}
