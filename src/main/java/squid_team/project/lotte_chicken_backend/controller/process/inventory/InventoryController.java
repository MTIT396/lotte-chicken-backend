package squid_team.project.lotte_chicken_backend.controller.process.inventory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.common.web.response.*;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import squid_team.project.lotte_chicken_backend.controller.dto.inventory.*;
import squid_team.project.lotte_chicken_backend.service.InventoryService;

import java.util.*;

import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@Tag(name = "14. Tồn kho", description = "Tồn nguyên liệu, lịch sử giao dịch và điều chỉnh kho.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class InventoryController {
    private final InventoryService service;

    private static <T> ResponseApi<T> ok(T d) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build();
    }

    @GetMapping("/inventory")
    @Operation(summary = "Tồn kho theo nguyên liệu", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Inventory.class)))
    public ResponseApi<?> inventory(@RequestParam Long storeId, @RequestParam(required = false) Long ingredientId) {
        return ok(service.inventory(storeId, ingredientId));
    }

    @GetMapping("/inventory/transactions")
    @Operation(summary = "Lịch sử giao dịch kho", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Transactions.class)))
    public ResponseApi<?> transactions(@RequestParam Long storeId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = service.transactions(storeId, Pagination.of(page, size));
        return ok(PageableObject.<List<InventoryService.TransactionData>>builder().content(p.getContent()).currentPage(p.getNumber()).totalPage(p.getTotalPages()).totalElements(p.getTotalElements()).build());
    }

    @PostMapping("/inventory/adjustments")
    @Operation(summary = "Điều chỉnh tăng hoặc giảm tồn kho", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Message.class)))
    public ResponseApi<?> adjust(@Valid @RequestBody InventoryAdjustmentRequest r, @io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        if (employee == null || employee.getId() == null) throw new IllegalArgumentException("Nhân viên chưa xác thực");
        service.adjust(r.getStoreId(), r.getIngredientId(), r.getQuantity(), r.getIncrease(), r.getNote(), employee.getId());
        return ok(Map.of("message", "Điều chỉnh tồn kho thành công"));
    }
}



