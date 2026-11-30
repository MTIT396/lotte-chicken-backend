package squid_team.project.lotte_chicken_backend.controller.process.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.controller.dto.order.OrderRequests.*;
import squid_team.project.lotte_chicken_backend.repository.model.order.OrderStatus;
import squid_team.project.lotte_chicken_backend.service.OrderService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import static squid_team.project.lotte_chicken_backend.controller.process.order.OrderResponses.*;

@Tag(name = "16. Đơn hàng", description = "Luồng DRAFT → PENDING_PAYMENT → PAID → PREPARING → COMPLETED. Chỉ sửa/hủy trước thanh toán; chi nhánh lấy từ JWT.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;

    @PostMapping
    @Operation(summary = "Tạo mới", description = "ORDER_CREATE. Tối đa 100 dòng; tên và giá món lấy từ menu chi nhánh. Không nhận giá từ client.")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody Create request, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        var items = request.items().stream().map(x -> new OrderService.ItemIn(x.menuItemId(), x.quantity(), x.discountAmount())).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(actorId(employee), request.customerId(),
                request.note(), request.discountAmount(), items)));
    }

    @GetMapping
    @Operation(summary = "Danh sách", description = "ORDER_VIEW. Lọc status và orderCode chính xác; chỉ thấy đơn cùng chi nhánh.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Orders.class)))
    public ResponseApi<?> list(@io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee, @RequestParam(required = false) OrderStatus status,
                               @RequestParam(required = false) String orderCode,
                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ok(page(service.list(actorId(employee), status, orderCode, Pagination.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "ORDER_VIEW. Chỉ xem đơn cùng chi nhánh.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> get(@PathVariable Long id, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.get(id, actorId(employee)));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Thêm món vào đơn", description = "ORDER_UPDATE. Chỉ DRAFT/PENDING_PAYMENT; sửa đơn xác nhận sẽ về DRAFT.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> add(@PathVariable Long id, @Valid @RequestBody Item request, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.add(id, actorId(employee), new OrderService.ItemIn(request.menuItemId(), request.quantity(), request.discountAmount())));
    }

    @PutMapping("/{id}/items/{itemId}")
    @Operation(summary = "Cập nhật", description = "ORDER_UPDATE. Giữ nguyên giá snapshot. Không truyền discountAmount để giữ mức giảm cũ.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> update(@PathVariable Long id, @PathVariable Long itemId, @Valid @RequestBody UpdateItem request,
                                 @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.update(id, itemId, actorId(employee), request.quantity(), request.discountAmount()));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Xóa món khỏi đơn", description = "ORDER_UPDATE. Chỉ xóa trước thanh toán.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> remove(@PathVariable Long id, @PathVariable Long itemId, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.remove(id, itemId, actorId(employee)));
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Xác nhận đơn để thanh toán", description = "ORDER_UPDATE. Đơn phải có món; chuyển DRAFT sang PENDING_PAYMENT.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> confirm(@PathVariable Long id, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.confirm(id, actorId(employee)));
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Thanh toán tiền mặt và gửi bếp", description = "ORDER_PAY. Chỉ PENDING_PAYMENT. cashReceived phải đủ. Chốt công thức, tạo tác vụ bếp, chưa trừ kho. Gọi lại cùng số tiền không tạo trùng.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> pay(@PathVariable Long id, @Valid @RequestBody Payment request, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.pay(id, actorId(employee), request.cashReceived()));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Hủy đơn chưa thanh toán", description = "ORDER_CANCEL. Bắt buộc lý do; chỉ DRAFT/PENDING_PAYMENT, không có payment PENDING. Đơn đã thu tiền dùng /refunds.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Order.class)))
    public ResponseApi<?> cancel(@PathVariable Long id, @Valid @RequestBody Cancel request, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.cancel(id, actorId(employee), request.reason()));
    }

    @GetMapping("/{id}/receipt")
    @Operation(summary = "Hóa đơn sau thanh toán", description = "ORDER_VIEW. Chỉ sau thanh toán. Trả hóa đơn JSON và tiền thừa; chưa phải hóa đơn thuế/PDF.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Receipt.class)))
    public ResponseApi<?> receipt(@PathVariable Long id, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.receipt(id, actorId(employee)));
    }

    static Long actorId(EmployeeDto employee) {
        return employee == null ? null : employee.getId();
    }
}


