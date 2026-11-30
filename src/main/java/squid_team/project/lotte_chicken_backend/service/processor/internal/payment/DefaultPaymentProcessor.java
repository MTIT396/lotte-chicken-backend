package squid_team.project.lotte_chicken_backend.service.processor.internal.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;
import squid_team.project.lotte_chicken_backend.repository.order.*;
import squid_team.project.lotte_chicken_backend.repository.payment.*;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IOrderProcessor;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPaymentProcessor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DefaultPaymentProcessor implements IPaymentProcessor {
    private final JpaPaymentMethodsRepository methods;
    private final JpaPaymentsRepository payments;
    private final JpaRefundsRepository refunds;
    private final JpaOrdersRepository orders;
    private final JpaPreparationTasksRepository tasks;
    private final IOrderProcessor orderProcessor;

    public JpaPaymentMethod createMethod(String code, String name) {
        code = text(code, 30, "Mã phương thức").toUpperCase(Locale.ROOT);
        if (!code.matches("[A-Z][A-Z0-9_]{0,29}"))
            throw new IllegalArgumentException("Mã phương thức chỉ gồm A-Z, số và dấu gạch dưới");
        if (methods.existsByCode(code)) throw new DuplicateDataException("Mã phương thức đã tồn tại");
        var method = new JpaPaymentMethod();
        method.setCode(code);
        method.setName(text(name, 100, "Tên phương thức"));
        return methods.saveAndFlush(method);
    }

    public JpaPaymentMethod updateMethod(Long id, String name, GeneralStatus status) {
        var method = method(id);
        if (name == null && status == null) throw new IllegalArgumentException("Phải cung cấp tên hoặc trạng thái");
        if (name != null) method.setName(text(name, 100, "Tên phương thức"));
        if (status != null) method.setStatus(status);
        return methods.saveAndFlush(method);
    }

    public JpaPayment create(Long orderId, Long methodId, BigDecimal cash, String key, JpaEmployee actor) {
        var order = lock(orderId, actor);
        cash = money(cash, false);
        key = text(key, 100, "Idempotency-Key");
        if (key.startsWith("LEGACY-"))
            throw new IllegalArgumentException("Idempotency-Key dùng tiền tố được dành riêng");
        return createLocked(order, methodId, cash, key, actor);
    }

    private JpaPayment createLocked(JpaOrder order, Long methodId, BigDecimal cash, String key, JpaEmployee actor) {
        var replay = payments.findByOrderIdAndIdempotencyKey(order.getId(), key);
        if (replay.isPresent()) {
            var existing = replay.get();
            require(existing.getPaymentMethod().getId().equals(methodId) && existing.getCashReceived().compareTo(cash) == 0,
                    "Idempotency-Key đã dùng với nội dung thanh toán khác");
            return existing;
        }
        require(order.getStatus() == OrderStatus.PENDING_PAYMENT && order.getPaidAt() == null, "Đơn phải chờ thanh toán");
        require(!order.getItems().isEmpty(), "Không thanh toán đơn rỗng");
        require(!payments.existsByOrderIdAndStatusIn(order.getId(), List.of(PaymentStatus.PENDING, PaymentStatus.SUCCESS)),
                "Đơn đã có thanh toán đang chờ hoặc thành công");
        var method = method(methodId);
        require(method.getStatus() == GeneralStatus.ACTIVE, "Phương thức thanh toán ngừng hoạt động");
        require("CASH".equals(method.getCode()), "Chưa tích hợp xử lý phương thức này; hiện chỉ hỗ trợ CASH");
        if (cash.compareTo(order.getTotalAmount()) < 0) throw new IllegalArgumentException("Tiền khách đưa chưa đủ");
        var payment = new JpaPayment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setPaymentCode(code("PAY-"));
        payment.setAmount(order.getTotalAmount());
        payment.setCashReceived(cash);
        payment.setIdempotencyKey(key);
        payment.setProcessedBy(actor);
        return payments.saveAndFlush(payment);
    }

    public JpaPayment process(Long id, PaymentStatus status, String note, JpaEmployee actor) {
        var orderId = payments.findOrderId(id, actor.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Thanh toán không tồn tại tại chi nhánh"));
        var order = lock(orderId, actor);
        var payment = payments.findById(id).orElseThrow(() -> new ResourceNotFound("Thanh toán không tồn tại"));
        if (status == null || status == PaymentStatus.PENDING)
            throw new IllegalArgumentException("Chỉ chuyển sang SUCCESS, FAILED hoặc CANCELLED");
        if (payment.getStatus() == status) return payment;
        require(payment.getStatus() == PaymentStatus.PENDING, "Thanh toán đã kết thúc, không thể đổi trạng thái");
        require("CASH".equals(payment.getPaymentMethod().getCode()), "Chưa tích hợp xử lý phương thức này");
        if (status == PaymentStatus.SUCCESS) {
            require(payment.getPaymentMethod().getStatus() == GeneralStatus.ACTIVE, "Phương thức thanh toán ngừng hoạt động");
            require(order.getTotalAmount().compareTo(payment.getAmount()) == 0, "Số tiền đơn đã thay đổi");
            orderProcessor.pay(orderId, actor, payment.getCashReceived());
            payment.setPaidAt(order.getPaidAt());
            payment.setTransactionReference(payment.getPaymentCode());
            payment.setProcessingNote(optionalNote(note));
        } else payment.setProcessingNote(text(note, 2000, "Lý do xử lý"));
        payment.setStatus(status);
        payment.setProcessedBy(actor);
        return payments.saveAndFlush(payment);
    }

    public JpaOrder cashCheckout(Long orderId, BigDecimal cash, JpaEmployee actor) {
        var order = lock(orderId, actor);
        cash = money(cash, false);
        var successful = payments.findByOrderIdAndStatus(orderId, PaymentStatus.SUCCESS);
        if (successful.isPresent()) {
            require("CASH".equals(successful.get().getPaymentMethod().getCode())
                    && successful.get().getCashReceived().compareTo(cash) == 0, "Đơn đã thanh toán với nội dung khác");
            return order;
        }
        var method = methods.findByCode("CASH").orElseThrow(() -> new ResourceNotFound("Chưa cấu hình phương thức CASH"));
        var pending = payments.findByOrderIdAndStatus(orderId, PaymentStatus.PENDING);
        if (pending.isPresent()) {
            // Do not take over another caller's pending request through the compatibility endpoint.
            throw new OrderConflictException("Hãy xử lý thanh toán đang chờ qua /payments/{id}/status");
        }
        var payment = createLocked(order, method.getId(), cash, "LEGACY-CASH-" + orderId, actor);
        require(payment.getStatus() == PaymentStatus.PENDING, "Lần thu tiền cũ đã kết thúc; tạo yêu cầu mới qua /payments");
        process(payment.getId(), PaymentStatus.SUCCESS, null, actor);
        return order;
    }

    public JpaRefund createRefund(Long paymentId, BigDecimal amount, String reason, String key, JpaEmployee actor) {
        var orderId = payments.findOrderId(paymentId, actor.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Thanh toán không tồn tại tại chi nhánh"));
        var order = lock(orderId, actor);
        var payment = payments.findById(paymentId).orElseThrow(() -> new ResourceNotFound("Thanh toán không tồn tại"));
        amount = money(amount, true);
        reason = text(reason, 2000, "Lý do hoàn tiền");
        key = text(key, 100, "Idempotency-Key");
        var replay = refunds.findByPaymentIdAndIdempotencyKey(paymentId, key);
        if (replay.isPresent()) {
            require(replay.get().getAmount().compareTo(amount) == 0 && replay.get().getReason().equals(reason),
                    "Idempotency-Key đã dùng với nội dung hoàn tiền khác");
            return replay.get();
        }
        require(payment.getStatus() == PaymentStatus.SUCCESS, "Chỉ hoàn thanh toán thành công");
        require("CASH".equals(payment.getPaymentMethod().getCode()), "Chưa tích hợp hoàn tiền phương thức này");
        refundPolicy(order, amount, payment);
        var committed = refunds.sumAmount(paymentId, List.of(RefundStatus.PENDING, RefundStatus.SUCCESS));
        require(committed.add(amount).compareTo(payment.getAmount()) <= 0, "Tổng hoàn thành công và đang chờ vượt số tiền đã thu");
        var refund = new JpaRefund();
        refund.setPayment(payment);
        refund.setRefundCode(code("REF-"));
        refund.setAmount(amount);
        refund.setReason(reason);
        refund.setIdempotencyKey(key);
        refund.setProcessedBy(actor);
        return refunds.saveAndFlush(refund);
    }

    public JpaRefund processRefund(Long id, RefundStatus status, String note, JpaEmployee actor) {
        var orderId = refunds.findOrderId(id, actor.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Hoàn tiền không tồn tại tại chi nhánh"));
        var order = lock(orderId, actor);
        var refund = refunds.findById(id).orElseThrow(() -> new ResourceNotFound("Hoàn tiền không tồn tại"));
        if (status == null || status == RefundStatus.PENDING)
            throw new IllegalArgumentException("Chỉ chuyển sang SUCCESS, FAILED hoặc CANCELLED");
        if (refund.getStatus() == status) return refund;
        require(refund.getStatus() == RefundStatus.PENDING, "Yêu cầu hoàn tiền đã kết thúc");
        if (status == RefundStatus.SUCCESS) {
            var payment = refund.getPayment();
            require(payment.getStatus() == PaymentStatus.SUCCESS && "CASH".equals(payment.getPaymentMethod().getCode()),
                    "Thanh toán không thể hoàn tiền mặt");
            refundPolicy(order, refund.getAmount(), payment);
            var successful = refunds.sumAmount(payment.getId(), List.of(RefundStatus.SUCCESS));
            require(successful.add(refund.getAmount()).compareTo(payment.getAmount()) <= 0, "Số tiền hoàn vượt số đã thu");
            if (order.getStatus() == OrderStatus.PAID) {
                var queued = tasks.findByOrderItemOrderIdOrderByIdAsc(orderId);
                require(queued.stream().allMatch(t -> t.getStatus() == PreparationStatus.QUEUED), "Đã bắt đầu chế biến, không thể hủy trước bếp");
                queued.forEach(t -> t.setStatus(PreparationStatus.CANCELLED));
                order.getItems().forEach(i -> i.setPreparationStatus(PreparationStatus.CANCELLED));
                order.setStatus(OrderStatus.CANCELLED);
                order.setCancellationReason(refund.getReason());
            }
            order.setRefundedAmount(order.getRefundedAmount().add(refund.getAmount()));
            order.setUpdatedAt(LocalDateTime.now());
            refund.setRefundedAt(LocalDateTime.now());
            refund.setProcessingNote(optionalNote(note));
        } else refund.setProcessingNote(text(note, 2000, "Lý do xử lý"));
        refund.setStatus(status);
        refund.setProcessedBy(actor);
        return refunds.saveAndFlush(refund);
    }

    private void refundPolicy(JpaOrder order, BigDecimal amount, JpaPayment payment) {
        require(order.getStatus() == OrderStatus.PAID || order.getStatus() == OrderStatus.COMPLETED,
                "Chỉ hoàn khi đơn chưa bắt đầu chế biến hoặc đã hoàn thành");
        if (order.getStatus() == OrderStatus.PAID)
            require(amount.compareTo(payment.getAmount()) == 0, "Đơn chưa chế biến phải hoàn toàn bộ");
    }

    private JpaOrder lock(Long id, JpaEmployee actor) {
        return orders.lockById(id, actor.getStoreId()).orElseThrow(() -> new ResourceNotFound("Đơn không tồn tại tại chi nhánh"));
    }

    private JpaPaymentMethod method(Long id) {
        return methods.findById(id).orElseThrow(() -> new ResourceNotFound("Phương thức thanh toán không tồn tại"));
    }

    private static BigDecimal money(BigDecimal amount, boolean positive) {
        if (amount == null || amount.signum() < (positive ? 1 : 0) || amount.compareTo(new BigDecimal("9999999999.99")) > 0)
            throw new IllegalArgumentException("Số tiền ngoài phạm vi DECIMAL(12,2)");
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Số tiền có tối đa 2 chữ số thập phân");
        }
    }

    private static String text(String value, int max, String field) {
        if (value == null || value.isBlank() || value.trim().length() > max)
            throw new IllegalArgumentException(field + " bắt buộc, tối đa " + max + " ký tự");
        return value.trim();
    }

    private static String optionalNote(String note) {
        return note == null ? null : text(note, 2000, "Ghi chú xử lý");
    }

    private static String code(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new OrderConflictException(message);
    }
}
