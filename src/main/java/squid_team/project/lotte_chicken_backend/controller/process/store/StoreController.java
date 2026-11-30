package squid_team.project.lotte_chicken_backend.controller.process.store;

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
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.enumeration.ResponseCode;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.controller.dto.store.CreateStoreRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.store.UpdateStoreRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.store.UpdateStoreStatusRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.store.StoreControllerMapper;
import squid_team.project.lotte_chicken_backend.service.StoreService;

@Tag(name = "06. Chi nhánh", description = "Quản lý thông tin và trạng thái chi nhánh.")
@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService service;
    private final StoreControllerMapper mapper;

    @PostMapping
    @Operation(summary = "Tạo chi nhánh", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Store.class)))
    public ResponseEntity<ResponseApi<?>> createStore(
            @Valid @RequestBody CreateStoreRequest request
    ) {

        var data = service.createStore(mapper.toDto(request));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(success(mapper.toResponse(data)));
    }

    @GetMapping
    @Operation(summary = "Danh sách chi nhánh", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Stores.class)))
    public ResponseEntity<ResponseApi<?>> getAllStores(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus status
    ) {


        var pageable = squid_team.project.lotte_chicken_backend.common.web.Pagination.of(page, size);
        var data = service.getAllStores(pageable, keyword, status);

        return ResponseEntity.ok(success(data));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết chi nhánh", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Store.class)))
    public ResponseEntity<ResponseApi<?>> getStoreById(
            @PathVariable Long id
    ) {

        var data = service.getStoreById(id);
        return ResponseEntity.ok(success(mapper.toResponse(data)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật chi nhánh", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Store.class)))
    public ResponseEntity<ResponseApi<?>> updateStore(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStoreRequest request
    ) {

        var data = service.updateStore(id, mapper.toDto(request));
        return ResponseEntity.ok(success(mapper.toResponse(data)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Store.class)))
    public ResponseEntity<ResponseApi<?>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStoreStatusRequest request
    ) {

        var data = service.updateStoreStatus(id, request.getStatus() == squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus.ACTIVE);
        return ResponseEntity.ok(success(mapper.toResponse(data)));
    }

    private <T> ResponseApi<T> success(T data) {
        return ResponseApi.<T>builder()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .status(true)
                .data(data)
                .build();
    }
}
