package squid_team.project.lotte_chicken_backend.service.provider.internal.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;
import squid_team.project.lotte_chicken_backend.repository.payment.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPaymentProvider;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultPaymentProvider implements IPaymentProvider {
    private final JpaPaymentMethodsRepository methods;
    private final JpaPaymentsRepository payments;
    private final JpaRefundsRepository refunds;

    public List<JpaPaymentMethod> methods(GeneralStatus status) {
        return methods.findAll(org.springframework.data.domain.Sort.by("id")).stream()
                .filter(m -> status == null || m.getStatus() == status).toList();
    }

    public JpaPaymentMethod method(Long id) {
        return methods.findById(id).orElseThrow(() -> new ResourceNotFound("Phương thức thanh toán không tồn tại"));
    }

    public JpaPayment payment(Long id, Long storeId) {
        return payments.findByIdAndOrderStoreId(id, storeId)
                .orElseThrow(() -> new ResourceNotFound("Thanh toán không tồn tại tại chi nhánh"));
    }

    public Page<JpaPayment> payments(Long storeId, Long orderId, PaymentStatus status, Pageable pageable) {
        Specification<JpaPayment> filter = (r, q, cb) -> cb.equal(r.get("order").get("store").get("id"), storeId);
        if (orderId != null) filter = filter.and((r, q, cb) -> cb.equal(r.get("order").get("id"), orderId));
        if (status != null) filter = filter.and((r, q, cb) -> cb.equal(r.get("status"), status));
        return payments.findAll(filter, pageable);
    }

    public JpaRefund refund(Long id, Long storeId) {
        return refunds.findByIdAndPaymentOrderStoreId(id, storeId)
                .orElseThrow(() -> new ResourceNotFound("Hoàn tiền không tồn tại tại chi nhánh"));
    }

    public Page<JpaRefund> refunds(Long storeId, Long paymentId, RefundStatus status, Pageable pageable) {
        Specification<JpaRefund> filter = (r, q, cb) -> cb.equal(r.get("payment").get("order").get("store").get("id"), storeId);
        if (paymentId != null) filter = filter.and((r, q, cb) -> cb.equal(r.get("payment").get("id"), paymentId));
        if (status != null) filter = filter.and((r, q, cb) -> cb.equal(r.get("status"), status));
        return refunds.findAll(filter, pageable);
    }

    public BigDecimal refunded(Long id) {
        return refunds.sumAmount(id, List.of(RefundStatus.SUCCESS));
    }

    public BigDecimal reserved(Long id) {
        return refunds.sumAmount(id, List.of(RefundStatus.PENDING));
    }
}
