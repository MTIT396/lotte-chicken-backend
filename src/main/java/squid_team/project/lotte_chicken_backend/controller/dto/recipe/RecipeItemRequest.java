package squid_team.project.lotte_chicken_backend.controller.dto.recipe;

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
public class RecipeItemRequest {
    @NotNull
    @Positive
    private Long ingredientId;
    @NotNull
    @DecimalMin(value = "0.001")
    @Digits(integer = 9, fraction = 3)
    private BigDecimal quantityRequired;
    @Size(max = 255)
    private String note;
}

