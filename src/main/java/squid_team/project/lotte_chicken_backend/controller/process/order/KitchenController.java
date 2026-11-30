package squid_team.project.lotte_chicken_backend.controller.process.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.repository.model.order.PreparationStatus;
import squid_team.project.lotte_chicken_backend.service.OrderService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import static squid_team.project.lotte_chicken_backend.controller.process.order.OrderResponses.*;

@Tag(name = "17. Bếp", description = "Hàng đợi bếp theo chi nhánh. Chỉ xuất nguyên liệu khi bắt đầu; hoàn tất mọi món sẽ hoàn tất đơn.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/kitchen/tasks")
public class KitchenController {
    private final OrderService service;

    @GetMapping
    @Operation(summary = "Danh sách", description = "KITCHEN_VIEW. Mặc định QUEUED/PREPARING, cũ nhất trước. status=COMPLETED để xem lịch sử.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Tasks.class)))
    public ResponseApi<?> list(@io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee, @RequestParam(required = false) PreparationStatus status,
                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pagination.of(page, size);
        return ok(page(service.tasks(OrderController.actorId(employee), status,
                PageRequest.of(page, size, Sort.by("createdAt", "id")))));
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Bắt đầu chế biến và xuất nguyên liệu", description = "KITCHEN_UPDATE. Chỉ đơn đã thanh toán. Xuất FIFO theo snapshot công thức, bỏ lô hết hạn. Thiếu kho trả 409 và rollback. Gọi lại không trừ kho thêm.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Task.class)))
    public ResponseApi<?> start(@PathVariable Long id, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.start(id, OrderController.actorId(employee)));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Hoàn thành chế biến", description = "KITCHEN_UPDATE. Chỉ tác vụ PREPARING; mọi món hoàn tất thì đơn COMPLETED. Gọi lại an toàn.")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Task.class)))
    public ResponseApi<?> complete(@PathVariable Long id, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return ok(service.complete(id, OrderController.actorId(employee)));
    }
}


