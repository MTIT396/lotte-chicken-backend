package squid_team.project.lotte_chicken_backend.controller.process.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import squid_team.project.lotte_chicken_backend.config.ApiSchemas;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import squid_team.project.lotte_chicken_backend.common.web.response.ResponseApi;
import squid_team.project.lotte_chicken_backend.service.OrderService;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

@Tag(name = "15. POS", description = "Menu đang bán theo chi nhánh nhân viên JWT. Permission POS_MENU_VIEW.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/pos")
public class PosController {
    private final OrderService service;

    @GetMapping("/menu")
    @Operation(summary = "Menu bán hàng POS", description = "")
    @ApiResponse(responseCode = "200", description = "Thành công", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiSchemas.PosMenu.class)))
    public ResponseApi<?> menu(@io.swagger.v3.oas.annotations.Parameter(hidden = true) @AuthenticationPrincipal EmployeeDto employee) {
        return OrderResponses.ok(service.menu(OrderController.actorId(employee)));
    }
}


