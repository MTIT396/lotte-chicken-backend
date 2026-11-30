package squid_team.project.lotte_chicken_backend.controller.process.supplier;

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

import java.util.List;

import squid_team.project.lotte_chicken_backend.controller.dto.supplier.*;
import squid_team.project.lotte_chicken_backend.service.SupplierService;

@Tag(name = "10. Nhà cung cấp", description = "Quản lý thông tin nhà cung cấp.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/suppliers")
public class SupplierController {
    private final SupplierService service;

    private static <T> ResponseApi<T> ok(T d) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build();
    }

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Supplier.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreateSupplierRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(r.getSupplierCode(), r.getName(), r.getContactPerson(), r.getPhone(), r.getEmail(), r.getAddress())));
    }

    @GetMapping
    @Operation(summary = "Danh sách", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Suppliers.class)))
    public ResponseApi<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) GeneralStatus status) {
        var p = service.list(Pagination.of(page, size), keyword, status);
        return ok(PageableObject.<List<SupplierService.SupplierResponseData>>builder().content(p.getContent()).currentPage(p.getNumber()).totalPage(p.getTotalPages()).totalElements(p.getTotalElements()).build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Supplier.class)))
    public ResponseApi<?> get(@PathVariable Long id) {
        return ok(service.get(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Supplier.class)))
    public ResponseApi<?> update(@PathVariable Long id, @Valid @RequestBody UpdateSupplierRequest r) {
        return ok(service.update(id, r.getName(), r.getContactPerson(), r.getPhone(), r.getEmail(), r.getAddress()));
    }
}


