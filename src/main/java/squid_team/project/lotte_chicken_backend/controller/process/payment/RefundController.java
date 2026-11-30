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
import squid_team.project.lotte_chicken_backend.repository.model.payment.RefundStatus;
import squid_team.project.lotte_chicken_backend.service.PaymentService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import static squid_team.project.lotte_chicken_backend.controller.process.payment.PaymentResponses.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/refunds")
@Tag(name = "20. Hoàn tiền", description = "Hoàn CASH cùng chi nhánh. PENDING giữ chỗ tiền hoàn; SUCCESS/FAILED/CANCELLED là trạng thái cuối. Không tự hoàn nguyên liệu.")
public class RefundController {
    private final PaymentService service;

    @PostMapping
    @Operation(summary = "Tạo yêu cầu hoàn tiền", description = "REFUND_CREATE. Idempotency-Key bắt buộc. Tổng PENDING+SUCCESS không vượt tiền đã thu. Đơn PAID chưa nấu: chỉ hoàn toàn bộ và chặn bắt đầu bếp. Đơn COMPLETED: hoàn một phần hoặc toàn bộ. Không hoàn khi PREPARING.")
    @ApiResponse(responseCode = "201", description = "Thành công hoặc trả lại yêu cầu cùng key", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Refund.class)))
    public ResponseEntity<ResponseApi<?>> create(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                                 @RequestHeader("Idempotency-Key") String key,
                                                 @Valid @RequestBody CreateRefund request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.createRefund(actorId(actor), request.paymentId(),
                request.amount(), request.reason(), key)));
    }

    @GetMapping
    @Operation(summary = "Danh sách hoàn tiền", description = "REFUND_VIEW. Lọc paymentId/status, phân trang trong chi nhánh JWT.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Refunds.class)))
    public ResponseApi<?> list(@Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                               @RequestParam(required = false) Long paymentId, @RequestParam(required = false) RefundStatus status,
                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ok(page(service.refunds(actorId(actor), paymentId, status, Pagination.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết yêu cầu hoàn tiền", description = "REFUND_VIEW. Chỉ cùng chi nhánh JWT.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Refund.class)))
    public ResponseApi<?> get(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor) {
        return ok(service.refund(actorId(actor), id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Xác nhận đã hoàn tiền mặt hoặc kết thúc yêu cầu", description = "REFUND_PROCESS. SUCCESS xác nhận đã giao tiền lại khách. Hoàn trước bếp sẽ hủy đơn/tác vụ; hoàn sau phục vụ giữ COMPLETED. FAILED/CANCELLED bắt buộc note và giải phóng khoản giữ chỗ. Gọi lại cùng trạng thái không hoàn thêm.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Refund.class)))
    public ResponseApi<?> process(@PathVariable Long id, @Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto actor,
                                  @Valid @RequestBody ProcessRefund request) {
        return ok(service.processRefund(actorId(actor), id, request.status(), request.note()));
    }
}
