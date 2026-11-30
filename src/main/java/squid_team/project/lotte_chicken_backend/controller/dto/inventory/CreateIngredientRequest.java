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
public class CreateIngredientRequest {
    @NotBlank
    @Size(max = 30)
    private String ingredientCode;
    @NotBlank
    @Size(max = 150)
    private String name;
    @NotNull
    @Positive
    private Long baseUnitId;
    @NotNull
    @DecimalMin("0")
    @Digits(integer = 9, fraction = 3)
    private BigDecimal minimumStock;
}

