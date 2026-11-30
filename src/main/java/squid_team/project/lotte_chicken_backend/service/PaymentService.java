package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IOrderProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPaymentProvider;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPaymentProcessor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {
    private final IOrderProvider actors;
    private final IPaymentProvider provider;
    private final IPaymentProcessor processor;

    public List<MethodData> methods(Long actorId, GeneralStatus status) {
        actors.actor(actorId, "PAYMENT_METHOD_VIEW");
        return provider.methods(status).stream().map(MethodData::of).toList();
    }

    @Transactional
    public MethodData createMethod(Long actorId, String code, String name) {
        actors.actor(actorId, "PAYMENT_METHOD_MANAGE");
        return MethodData.of(processor.createMethod(code, name));
    }

    @Transactional
    public MethodData updateMethod(Long actorId, Long id, String name, GeneralStatus status) {
        actors.actor(actorId, "PAYMENT_METHOD_MANAGE");
        return MethodData.of(processor.updateMethod(id, name, status));
    }

    @Transactional
    public PaymentData create(Long actorId, Long orderId, Long methodId, BigDecimal cash, String key) {
        return paymentData(processor.create(orderId, methodId, cash, key, actors.actor(actorId, "PAYMENT_CREATE")));
    }

    @Transactional
    public PaymentData process(Long actorId, Long id, PaymentStatus status, String note) {
        return paymentData(processor.process(id, status, note, actors.actor(actorId, "PAYMENT_PROCESS")));
    }

    public PaymentData get(Long actorId, Long id) {
        var actor = actors.actor(actorId, "PAYMENT_VIEW");
        return paymentData(provider.payment(id, actor.getStoreId()));
    }

    public Page<PaymentData> list(Long actorId, Long orderId, PaymentStatus status, Pageable pageable) {
        var actor = actors.actor(actorId, "PAYMENT_VIEW");
        return provider.payments(actor.getStoreId(), orderId, status, pageable).map(this::paymentData);
    }

    @Transactional
    public RefundData createRefund(Long actorId, Long paymentId, BigDecimal amount, String reason, String key) {
        return RefundData.of(processor.createRefund(paymentId, amount, reason, key, actors.actor(actorId, "REFUND_CREATE")));
    }

    @Transactional
    public RefundData processRefund(Long actorId, Long id, RefundStatus status, String note) {
        return RefundData.of(processor.processRefund(id, status, note, actors.actor(actorId, "REFUND_PROCESS")));
    }

    public RefundData refund(Long actorId, Long id) {
        var actor = actors.actor(actorId, "REFUND_VIEW");
        return RefundData.of(provider.refund(id, actor.getStoreId()));
    }

    public Page<RefundData> refunds(Long actorId, Long paymentId, RefundStatus status, Pageable pageable) {
        var actor = actors.actor(actorId, "REFUND_VIEW");
        return provider.refunds(actor.getStoreId(), paymentId, status, pageable).map(RefundData::of);
    }

    private PaymentData paymentData(JpaPayment payment) {
        var refunded = provider.refunded(payment.getId());
        var reserved = provider.reserved(payment.getId());
        var available = payment.getStatus() == PaymentStatus.SUCCESS
                ? payment.getAmount().subtract(refunded).subtract(reserved) : BigDecimal.ZERO;
        return new PaymentData(payment.getId(), payment.getOrder().getId(), payment.getOrder().getOrderCode(),
                payment.getPaymentMethod().getId(), payment.getPaymentMethod().getCode(), payment.getPaymentCode(),
                payment.getAmount(), payment.getCashReceived(), payment.getCashReceived().subtract(payment.getAmount()),
                payment.getStatus(), payment.getTransactionReference(), payment.getProcessedBy().getId(),
                payment.getProcessingNote(), payment.getPaidAt(), payment.getCreatedAt(), refunded, reserved, available);
    }

    public record MethodData(Long id, String code, String name, GeneralStatus status, LocalDateTime createdAt) {
        static MethodData of(JpaPaymentMethod x) {
            return new MethodData(x.getId(), x.getCode(), x.getName(), x.getStatus(), x.getCreatedAt());
        }
    }

    public record PaymentData(Long id, Long orderId, String orderCode, Long paymentMethodId, String paymentMethodCode,
                              String paymentCode, BigDecimal amount, BigDecimal cashReceived, BigDecimal changeAmount,
                              PaymentStatus status, String transactionReference, Long processedBy,
                              String processingNote,
                              LocalDateTime paidAt, LocalDateTime createdAt, BigDecimal refundedAmount,
                              BigDecimal pendingRefundAmount, BigDecimal refundableAmount) {
    }

    public record RefundData(Long id, Long paymentId, Long orderId, String refundCode, BigDecimal amount,
                             String reason, RefundStatus status, Long processedBy, String processingNote,
                             LocalDateTime refundedAt, LocalDateTime createdAt) {
        static RefundData of(JpaRefund x) {
            return new RefundData(x.getId(), x.getPayment().getId(), x.getPayment().getOrder().getId(),
                    x.getRefundCode(), x.getAmount(), x.getReason(), x.getStatus(), x.getProcessedBy().getId(),
                    x.getProcessingNote(), x.getRefundedAt(), x.getCreatedAt());
        }
    }
}
