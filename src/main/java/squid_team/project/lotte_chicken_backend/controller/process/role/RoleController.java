package squid_team.project.lotte_chicken_backend.controller.process.role;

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
import squid_team.project.lotte_chicken_backend.controller.dto.roles.CreateRoleRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.UpdateRolePermissionsRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.UpdateRoleRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.roles.RoleControllerMapper;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.RoleService;

@Tag(name = "04. Vai trò", description = "Quản lý vai trò và thay thế quyền được gán.")
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService service;
    private final RoleControllerMapper mapper;

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Role.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreateRoleRequest request) {
        var data = service.create(mapper.toDto(request));
        var formatData = mapper.toResponse(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                success(formatData)
        );
    }

    @GetMapping
    @Operation(summary = "Tìm kiếm và phân trang", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Roles.class)))
    public ResponseEntity<ResponseApi<?>> search(
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword, @RequestParam(required = false) GeneralStatus status) {
        var data = service.search(Pagination.of(page - 1, size), keyword, status);
        return ResponseEntity.ok(success(data));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Role.class)))
    public ResponseEntity<ResponseApi<?>> get(@PathVariable Long id) {
        return ResponseEntity.ok(success(mapper.toResponse(service.getById(id))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Role.class)))
    public ResponseEntity<ResponseApi<?>> update(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        return ResponseEntity.ok(success(mapper.toResponse(service.update(id, mapper.toDto(request)))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Ngừng hoạt động", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Role.class)))
    public ResponseEntity<ResponseApi<?>> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(success(mapper.toResponse(service.deactivate(id))));
    }

    @PutMapping("/{id}/permissions")
    @Operation(summary = "Thay thế toàn bộ quyền của vai trò", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Role.class)))
    public ResponseEntity<ResponseApi<?>> replacePermissions(@PathVariable Long id, @Valid @RequestBody UpdateRolePermissionsRequest request) {
        return ResponseEntity.ok(success(mapper.toResponse(service.replacePermissions(id, request.getPermissionIds()))));
    }

    private <T> ResponseApi<T> success(T data) {
        return ResponseApi.<T>builder().status(true).code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).data(data).build();
    }
}


