package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemRecipeResponse {
    private Long id;
    private Long menuItemId;
    private Integer version;
    private RecipeStatus status;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private List<RecipeItemResponse> items;
}

