package squid_team.project.lotte_chicken_backend.controller.dto.purchase;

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
public class CreatePurchaseOrderRequest {
    @NotNull
    @Positive
    private Long storeId;
    @NotNull
    @Positive
    private Long supplierId;
    @NotNull
    @Positive
    private Long employeeId;
    @Size(max = 2000)
    private String note;
    @NotEmpty
    private List<@Valid PurchaseOrderItemRequest> items;
}

