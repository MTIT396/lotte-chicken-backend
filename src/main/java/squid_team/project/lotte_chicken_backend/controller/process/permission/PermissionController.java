package squid_team.project.lotte_chicken_backend.controller.process.permission;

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
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.CreatePermissionRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.UpdatePermissionRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.permissions.PermissionControllerMapper;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.PermissionService;

@Tag(name = "05. Quyền", description = "Quản lý quyền truy cập và danh sách module quyền.")
@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {
    private final PermissionService service;
    private final PermissionControllerMapper mapper;

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Permission.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreatePermissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(success(mapper.toResponse(service.create(mapper.toDto(request)))));
    }

    @GetMapping
    @Operation(summary = "Tìm kiếm và phân trang", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Permissions.class)))
    public ResponseEntity<ResponseApi<?>> search(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword, @RequestParam(required = false) GeneralStatus status,
            @RequestParam(required = false) String module) {
        return ResponseEntity.ok(success(service.search(Pagination.of(page, size), keyword, status, module)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Permission.class)))
    public ResponseEntity<ResponseApi<?>> get(@PathVariable Long id) {
        return ResponseEntity.ok(success(mapper.toResponse(service.getById(id))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Permission.class)))
    public ResponseEntity<ResponseApi<?>> update(@PathVariable Long id, @Valid @RequestBody UpdatePermissionRequest request) {
        return ResponseEntity.ok(success(mapper.toResponse(service.update(id, mapper.toDto(request)))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Ngừng hoạt động", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Permission.class)))
    public ResponseEntity<ResponseApi<?>> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(success(mapper.toResponse(service.deactivate(id))));
    }

    @GetMapping("/modules")
    @Operation(summary = "Danh sách module có quyền hoạt động", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Strings.class)))
    public ResponseEntity<ResponseApi<?>> modules() {
        return ResponseEntity.ok(success(service.getModules()));
    }

    private <T> ResponseApi<T> success(T data) {
        return ResponseApi.<T>builder().status(true).code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).data(data).build();
    }
}


