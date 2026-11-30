package squid_team.project.lotte_chicken_backend.controller.dto.menu;

import lombok.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStoreMenuItemRequest {
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal sellingPrice;
    @NotNull
    private Boolean isAvailable;
}

