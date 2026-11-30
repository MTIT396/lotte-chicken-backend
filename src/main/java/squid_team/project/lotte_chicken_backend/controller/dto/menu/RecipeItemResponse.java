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
public class RecipeItemResponse {
    private Long ingredientId;
    private String ingredientCode;
    private String ingredientName;
    private GeneralStatus ingredientStatus;
    private Long baseUnitId;
    private String unitCode;
    private String unitName;
    private String unitType;
    private BigDecimal quantityRequired;
    private String note;
}

