package squid_team.project.lotte_chicken_backend.controller.process.recipe;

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

import squid_team.project.lotte_chicken_backend.controller.dto.recipe.*;
import squid_team.project.lotte_chicken_backend.service.RecipeCrudService;

import java.util.*;

@Tag(name = "12. Công thức", description = "Phiên bản công thức, thời gian hiệu lực và định lượng nguyên liệu.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/recipes")
public class RecipeController {
    private final RecipeCrudService service;

    private static <T> ResponseApi<T> ok(T d) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build();
    }

    private static List<RecipeCrudService.RecipeIn> items(List<RecipeItemRequest> xs) {
        return xs.stream().map(x -> new RecipeCrudService.RecipeIn(x.getIngredientId(), x.getQuantityRequired(), x.getNote())).toList();
    }

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Recipe.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreateRecipeRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(r.getMenuItemId(), r.getVersion(), r.getStatus(), r.getEffectiveFrom(), r.getEffectiveTo(), items(r.getItems()))));
    }

    @GetMapping
    @Operation(summary = "Danh sách", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Recipes.class)))
    public ResponseApi<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var p = service.list(Pagination.of(page, size));
        return ok(PageableObject.<List<RecipeCrudService.RecipeData>>builder().content(p.getContent()).currentPage(p.getNumber()).totalPage(p.getTotalPages()).totalElements(p.getTotalElements()).build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Recipe.class)))
    public ResponseApi<?> get(@PathVariable Long id) {
        return ok(service.get(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Recipe.class)))
    public ResponseApi<?> update(@PathVariable Long id, @Valid @RequestBody UpdateRecipeRequest r) {
        return ok(service.update(id, r.getStatus(), r.getEffectiveFrom(), r.getEffectiveTo(), items(r.getItems())));
    }
}


