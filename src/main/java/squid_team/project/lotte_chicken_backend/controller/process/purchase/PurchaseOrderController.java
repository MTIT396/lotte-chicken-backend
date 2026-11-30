package squid_team.project.lotte_chicken_backend.controller.process.purchase;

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

import squid_team.project.lotte_chicken_backend.controller.dto.purchase.*;
import squid_team.project.lotte_chicken_backend.service.PurchaseOrderService;

import java.util.*;

@Tag(name = "13. Nhập hàng", description = "Tạo phiếu đặt hàng và nhận hàng vào kho.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/purchase-orders")
public class PurchaseOrderController {
    private final PurchaseOrderService service;

    private static <T> ResponseApi<T> ok(T d) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build();
    }

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Purchase.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreatePurchaseOrderRequest r) {
        var items = r.getItems().stream().map(x -> new PurchaseOrderService.ItemIn(x.getIngredientId(), x.getOrderedQuantity(), x.getUnitCost())).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(r.getStoreId(), r.getSupplierId(), r.getEmployeeId(), r.getNote(), items)));
    }

    @GetMapping
    @Operation(summary = "Danh sách", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Purchases.class)))
    public ResponseApi<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = service.list(Pagination.of(page, size));
        return ok(PageableObject.<List<PurchaseOrderService.OrderData>>builder()
                .content(p.getContent())
                .currentPage(p.getNumber())
                .totalPage(p.getTotalPages())
                .totalElements(p.getTotalElements())
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Purchase.class)))
    public ResponseApi<?> get(@PathVariable Long id) {
        return ok(service.get(id));
    }

    @PostMapping("/{id}/receive")
    @Operation(summary = "Nhận hàng và nhập kho", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Purchase.class)))
    public ResponseApi<?> receive(@PathVariable Long id) {
        return ok(service.receive(id));
    }
}


