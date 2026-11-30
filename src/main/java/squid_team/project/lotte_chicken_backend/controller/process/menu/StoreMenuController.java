package squid_team.project.lotte_chicken_backend.controller.process.menu;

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
import squid_team.project.lotte_chicken_backend.common.web.response.*;
import squid_team.project.lotte_chicken_backend.controller.dto.menu.*;
import squid_team.project.lotte_chicken_backend.controller.mapper.menu.*;
import squid_team.project.lotte_chicken_backend.service.StoreMenuService;

@Tag(name = "09. Menu chi nhánh", description = "Giá bán và tình trạng bán riêng theo chi nhánh.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/stores/{storeId}/menu")
public class StoreMenuController {
    private final StoreMenuService service;
    private final MenuControllerMapper mapper;

    @GetMapping
    @Operation(summary = "Menu và giá bán của chi nhánh", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.StoreMenu.class)))
    public ResponseEntity<ResponseApi<?>> getMenu(@PathVariable Long storeId, @RequestParam(required = false) Boolean available) {
        return ResponseEntity.ok(MenuResponses.success(mapper.storeItems(service.getMenu(storeId, available))));
    }

    @GetMapping("/available")
    @Operation(summary = "Menu đang bán tại chi nhánh", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.StoreMenu.class)))
    public ResponseEntity<ResponseApi<?>> available(@PathVariable Long storeId) {
        return ResponseEntity.ok(MenuResponses.success(mapper.storeItems(service.getMenu(storeId, true))));
    }

    @PutMapping("/{menuItemId}")
    @Operation(summary = "Thiết lập giá và tình trạng bán", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.StoreMenuItem.class)))
    public ResponseEntity<ResponseApi<?>> upsert(@PathVariable Long storeId, @PathVariable Long menuItemId, @Valid @RequestBody UpdateStoreMenuItemRequest request) {
        return ResponseEntity.ok(MenuResponses.success(mapper.toResponse(service.upsert(storeId, menuItemId, mapper.toDto(request)))));
    }
}


