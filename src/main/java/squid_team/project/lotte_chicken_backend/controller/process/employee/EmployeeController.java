package squid_team.project.lotte_chicken_backend.controller.process.employee;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.CreateEmployeeRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.EmployeeResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.UpdateEmployeeRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.employees.UpdateEmployeeStatusRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.employee.EmployeeControllerMapper;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.EmployeeService;

import java.util.List;


@Tag(name = "02. Nhân viên", description = "Quản lý thông tin, trạng thái và xóa mềm nhân viên.")
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {
    private final EmployeeService employeeService;
    private final EmployeeControllerMapper employeeControllerMapper;

    @PostMapping
    @Operation(summary = "Tạo nhân viên", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Employee.class)))
    public ResponseEntity<ResponseApi<EmployeeResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {
        var data = employeeService.createNewEmployee(employeeControllerMapper.toDto(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(success("Tạo nhân viên thành công", employeeControllerMapper.toDomain(data)));
    }

    @GetMapping
    @Operation(summary = "Danh sách nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Employees.class)))
    public ResponseEntity<ResponseApi<?>> getAllEmployees(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) EmployeeStatus status,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = Pagination.of(page - 1, size);
        var data = employeeService.getAllEmployees(pageable, storeId, status, keyword);
        var formatData = employeeControllerMapper.toDomain(data);
        return ResponseEntity.ok(success("Lấy danh sách nhân viên thành công", formatData));
    }

    @GetMapping("/{employeeId}")
    @Operation(summary = "Chi tiết nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Employee.class)))
    public ResponseEntity<ResponseApi<EmployeeResponse>> getEmployeeById(
            @PathVariable Long employeeId) {
        var data = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.ok(success(
                "Lấy thông tin nhân viên thành công",
                employeeControllerMapper.toDomain(data)
        ));
    }

    @PutMapping("/{employeeId}")
    @Operation(summary = "Cập nhật nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Employee.class)))
    public ResponseEntity<ResponseApi<EmployeeResponse>> updateEmployee(
            @PathVariable Long employeeId,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        var data = employeeService.updateEmployee(
                employeeControllerMapper.toDto(request), employeeId
        );
        return ResponseEntity.ok(success(
                "Cập nhật nhân viên thành công",
                employeeControllerMapper.toDomain(data)
        ));
    }

    @PatchMapping("/{employeeId}/status")
    @Operation(summary = "Cập nhật trạng thái nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Employee.class)))
    public ResponseEntity<ResponseApi<EmployeeResponse>> updateEmployeeStatus(
            @PathVariable Long employeeId,
            @Valid @RequestBody UpdateEmployeeStatusRequest request) {
        var data = employeeService.updateEmployeeStatus(employeeId, request.getStatus());
        return ResponseEntity.ok(success(
                "Cập nhật trạng thái nhân viên thành công",
                employeeControllerMapper.toDomain(data)
        ));
    }

    @DeleteMapping("/{employeeId}")
    @Operation(summary = "Xóa mềm nhân viên", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Empty.class)))
    public ResponseEntity<ResponseApi<Void>> deleteEmployee(@PathVariable Long employeeId) {
        employeeService.deleteEmployee(employeeId);
        return ResponseEntity.ok(success("Xóa nhân viên thành công", null));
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

