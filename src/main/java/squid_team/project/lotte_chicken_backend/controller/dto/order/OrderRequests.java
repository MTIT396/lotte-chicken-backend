package squid_team.project.lotte_chicken_backend.controller.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public final class OrderRequests {
    private OrderRequests() {
    }

    public record Item(@NotNull @Positive Long menuItemId,
                       @NotNull @Min(1) @Max(9999) Integer quantity,
                       @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal discountAmount) {
    }

    public record Create(@Positive Long customerId, @Size(max = 2000) String note,
                         @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal discountAmount,
                         @NotNull @Size(max = 100) List<@NotNull @Valid Item> items) {
    }

    public record UpdateItem(@NotNull @Min(1) @Max(9999) Integer quantity,
                             @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal discountAmount) {
    }

    public record Payment(@NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2) BigDecimal cashReceived) {
    }

    public record Cancel(@NotBlank @Size(max = 2000) String reason) {
    }
}
