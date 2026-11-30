package squid_team.project.lotte_chicken_backend.controller.dto.recipe;

import lombok.*;
import jakarta.validation.constraints.*;

import java.math.*;
import java.time.*;
import java.util.*;

import jakarta.validation.Valid;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRecipeRequest {
    @NotNull
    private RecipeStatus status;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    @NotEmpty
    private List<@Valid RecipeItemRequest> items;
}

