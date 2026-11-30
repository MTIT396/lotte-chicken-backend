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
public class PurchaseOrderResponse {
    Long id;
    String purchaseCode;
    Long storeId;
    Long supplierId;
    Long employeeId;
    PurchaseOrderStatus status;
    BigDecimal totalAmount;
    String note;
    LocalDateTime orderedAt;
    LocalDateTime receivedAt;
    List<PurchaseOrderItemResponse> items;
}

