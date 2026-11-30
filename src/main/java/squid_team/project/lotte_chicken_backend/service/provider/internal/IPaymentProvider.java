package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;

import java.math.BigDecimal;
import java.util.List;

public interface IPaymentProvider {
    List<JpaPaymentMethod> methods(GeneralStatus status);

    JpaPaymentMethod method(Long id);

    JpaPayment payment(Long id, Long storeId);

    Page<JpaPayment> payments(Long storeId, Long orderId, PaymentStatus status, Pageable pageable);

    JpaRefund refund(Long id, Long storeId);

    Page<JpaRefund> refunds(Long storeId, Long paymentId, RefundStatus status, Pageable pageable);

    BigDecimal refunded(Long paymentId);

    BigDecimal reserved(Long paymentId);
}
