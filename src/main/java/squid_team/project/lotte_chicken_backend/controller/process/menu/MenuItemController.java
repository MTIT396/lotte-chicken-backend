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
import squid_team.project.lotte_chicken_backend.common.web.Pagination;
import squid_team.project.lotte_chicken_backend.controller.dto.menu.*;
import squid_team.project.lotte_chicken_backend.controller.mapper.menu.*;
import squid_team.project.lotte_chicken_backend.service.MenuItemService;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Tag(name = "08. Món ăn", description = "Quản lý món ăn, trạng thái và công thức hiệu lực.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/menu-items")
public class MenuItemController {
    private final MenuItemService service;
    private final MenuControllerMapper mapper;
    private final MenuRecipeControllerMapper recipeMapper;

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuItem.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreateMenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(MenuResponses.success(mapper.toResponse(service.create(mapper.toDto(request)))));
    }

    @GetMapping
    @Operation(summary = "Danh sách và bộ lọc", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuItems.class)))
    public ResponseEntity<ResponseApi<?>> findAll(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) GeneralStatus status, @RequestParam(required = false) Long categoryId) {
        var data = service.findAll(Pagination.of(page - 1, size), keyword, status, categoryId).map(mapper::toResponse);
        return ResponseEntity.ok(MenuResponses.success(MenuResponses.page(data)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuItem.class)))
    public ResponseEntity<ResponseApi<?>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(MenuResponses.success(mapper.toResponse(service.getById(id))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuItem.class)))
    public ResponseEntity<ResponseApi<?>> update(@PathVariable Long id, @Valid @RequestBody UpdateMenuItemRequest request) {
        return ResponseEntity.ok(MenuResponses.success(mapper.toResponse(service.update(id, mapper.toDto(request)))));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuItem.class)))
    public ResponseEntity<ResponseApi<?>> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateMenuItemStatusRequest request) {
        return ResponseEntity.ok(MenuResponses.success(mapper.toResponse(service.updateStatus(id, request.getStatus()))));
    }

    @GetMapping("/{id}/recipe")
    @Operation(summary = "Công thức đang có hiệu lực", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.MenuRecipe.class)))
    public ResponseEntity<ResponseApi<?>> recipe(@PathVariable Long id) {
        return ResponseEntity.ok(MenuResponses.success(recipeMapper.toResponse(service.getRecipe(id))));
    }
}


