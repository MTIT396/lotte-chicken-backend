package squid_team.project.lotte_chicken_backend.controller.dto.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.payment.PaymentStatus;
import squid_team.project.lotte_chicken_backend.repository.model.payment.RefundStatus;

import java.math.BigDecimal;

public final class PaymentRequests {
    private PaymentRequests() {
    }

    @Schema(name = "CreatePaymentMethodRequest")
    public record CreateMethod(@NotBlank @Size(max = 30) String code, @NotBlank @Size(max = 100) String name) {
    }

    @Schema(name = "UpdatePaymentMethodRequest")
    public record UpdateMethod(@Size(min = 1, max = 100) String name, GeneralStatus status) {
    }

    @Schema(name = "CreatePaymentRequest")
    public record CreatePayment(@NotNull @Positive Long orderId, @NotNull @Positive Long paymentMethodId,
                                @NotNull @DecimalMin("0") @Digits(integer = 10, fraction = 2)
                                @Schema(description = "Tiền mặt khách đưa; amount lấy từ tổng tiền đơn, không lấy từ client", example = "100000")
                                BigDecimal cashReceived) {
    }

    @Schema(name = "ProcessPaymentRequest")
    public record ProcessPayment(
            @NotNull @Schema(allowableValues = {"SUCCESS", "FAILED", "CANCELLED"}) PaymentStatus status,
            @Size(max = 2000) String note) {
    }

    @Schema(name = "CreateRefundRequest")
    public record CreateRefund(@NotNull @Positive Long paymentId,
                               @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 10, fraction = 2) BigDecimal amount,
                               @NotBlank @Size(max = 2000) String reason) {
    }

    @Schema(name = "ProcessRefundRequest")
    public record ProcessRefund(
            @NotNull @Schema(allowableValues = {"SUCCESS", "FAILED", "CANCELLED"}) RefundStatus status,
            @Size(max = 2000) String note) {
    }
}
