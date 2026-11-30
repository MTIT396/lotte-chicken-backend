package squid_team.project.lotte_chicken_backend.controller.process.role;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.EmployeeRoleResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.store.UpdateEmployeeRolesRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.roles.EmployeeRoleControllerMapper;
import squid_team.project.lotte_chicken_backend.service.EmployeeRoleService;

import java.util.List;

@Tag(name = "03. Vai trò nhân viên", description = "Xem và thay thế toàn bộ danh sách vai trò của nhân viên.")
@RestController
@RequestMapping("/api/v1/employees/{employeeId}/roles")
@RequiredArgsConstructor
public class EmployeeRoleController {

    private final EmployeeRoleService employeeRoleService;
    private final EmployeeRoleControllerMapper mapper;

    @GetMapping
    @Operation(summary = "Danh sách vai trò của nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.EmployeeRoles.class)))
    public ResponseEntity<ResponseApi<List<EmployeeRoleResponse>>> getEmployeeRoles(
            @PathVariable Long employeeId) {
        var data = mapper.toResponse(employeeRoleService.getEmployeeRoles(employeeId));
        return ResponseEntity.ok(success("Lấy danh sách role thành công", data));
    }

    @PutMapping
    @Operation(summary = "Thay thế toàn bộ vai trò nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.EmployeeRoles.class)))
    public ResponseEntity<ResponseApi<List<EmployeeRoleResponse>>> replaceEmployeeRoles(
            @PathVariable Long employeeId,
            @Valid @RequestBody UpdateEmployeeRolesRequest request) {
        var data = employeeRoleService.replaceEmployeeRoles(
                employeeId, mapper.toDto(request)
        );
        return ResponseEntity.ok(success(
                "Cập nhật role cho nhân viên thành công",
                mapper.toResponse(data)
        ));
    }

    private <T> ResponseApi<T> success(String message, T data) {
        return ResponseApi.<T>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(message)
                .status(true)
                .data(data)
                .build();
    }
}

