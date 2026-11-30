package squid_team.project.lotte_chicken_backend.controller.dto.inventory;

import lombok.*;
import jakarta.validation.constraints.*;

import java.math.*;
import java.time.*;
import java.util.*;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientResponse {
    Long id;
    String ingredientCode;
    String name;
    Long baseUnitId;
    String unitCode;
    String unitName;
    String unitType;
    BigDecimal minimumStock;
    GeneralStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

