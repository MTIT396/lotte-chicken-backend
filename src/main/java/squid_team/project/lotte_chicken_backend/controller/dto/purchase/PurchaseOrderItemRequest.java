package squid_team.project.lotte_chicken_backend.controller.dto.purchase;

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
public class PurchaseOrderItemRequest {
    @NotNull
    @Positive
    private Long ingredientId;
    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 9, fraction = 3)
    private BigDecimal orderedQuantity;
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal unitCost;
}

