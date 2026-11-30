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
public class RecipeResponse {
    Long id;
    Long menuItemId;
    String menuItemName;
    Integer version;
    RecipeStatus status;
    LocalDateTime effectiveFrom;
    LocalDateTime effectiveTo;
    LocalDateTime createdAt;
    List<RecipeItemResponse> items;
}

