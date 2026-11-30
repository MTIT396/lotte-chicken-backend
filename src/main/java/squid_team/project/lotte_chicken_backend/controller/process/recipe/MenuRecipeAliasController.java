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

import squid_team.project.lotte_chicken_backend.service.RecipeCrudService;

@Tag(name = "12. Công thức", description = "Đường dẫn tương thích lấy công thức hiệu lực theo món.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/menu/items")
public class MenuRecipeAliasController {
    private final RecipeCrudService service;

    @GetMapping("/{id}/recipe")
    @Operation(summary = "Xem chi tiết", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.Recipe.class)))
    public ResponseApi<?> get(@PathVariable Long id) {
        return ResponseApi.<Object>builder().code(ResponseCode.SUCCESS.getCode()).message(ResponseCode.SUCCESS.getMessage()).status(true).data(service.menuRecipe(id)).build();
    }
}


