package squid_team.project.lotte_chicken_backend.controller.process.inventory;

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

import squid_team.project.lotte_chicken_backend.controller.dto.inventory.*;
import squid_team.project.lotte_chicken_backend.service.IngredientService;

@Tag(name = "11. Nguyên liệu", description = "Quản lý nguyên liệu, đơn vị gốc và ngưỡng tồn kho.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ingredients")
public class IngredientController {
    private final IngredientService service;

    private static <T> ResponseApi<T> ok(T d) {
        return ResponseApi.<T>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(d).build();
    }

    @PostMapping
    @Operation(summary = "Tạo mới", description = "")
    @ApiResponse(responseCode = "201", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Ingredient.class)))
    public ResponseEntity<ResponseApi<?>> create(@Valid @RequestBody CreateIngredientRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ok(service.create(r.getIngredientCode(), r.getName(), r.getBaseUnitId(), r.getMinimumStock())));
    }

    @GetMapping
    @Operation(summary = "Danh sách", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Ingredients.class)))
    public ResponseApi<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String keyword, @RequestParam(required = false) GeneralStatus status) {
        var p = service.list(Pagination.of(page, size), keyword, status);
        return ok(PageableObject.<List<IngredientService.IngredientData>>builder().content(p.getContent()).currentPage(p.getNumber()).totalPage(p.getTotalPages()).totalElements(p.getTotalElements()).build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Ingredient.class)))
    public ResponseApi<?> get(@PathVariable Long id) {
        return ok(service.get(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Ingredient.class)))
    public ResponseApi<?> update(@PathVariable Long id, @Valid @RequestBody UpdateIngredientRequest r) {
        return ok(service.update(id, r.getName(), r.getBaseUnitId(), r.getMinimumStock()));
    }
}


