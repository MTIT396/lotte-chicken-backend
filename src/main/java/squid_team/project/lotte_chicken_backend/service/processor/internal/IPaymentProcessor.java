package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.order.JpaOrder;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;

import java.math.BigDecimal;

public interface IPaymentProcessor {
    JpaPaymentMethod createMethod(String code, String name);

    JpaPaymentMethod updateMethod(Long id, String name, GeneralStatus status);

    JpaPayment create(Long orderId, Long methodId, BigDecimal cash, String key, JpaEmployee actor);

    JpaPayment process(Long id, PaymentStatus status, String note, JpaEmployee actor);

    JpaOrder cashCheckout(Long orderId, BigDecimal cash, JpaEmployee actor);

    JpaRefund createRefund(Long paymentId, BigDecimal amount, String reason, String key, JpaEmployee actor);

    JpaRefund processRefund(Long id, RefundStatus status, String note, JpaEmployee actor);
}
