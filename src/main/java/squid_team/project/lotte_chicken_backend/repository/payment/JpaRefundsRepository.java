package squid_team.project.lotte_chicken_backend.repository.payment;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;

public interface JpaRefundsRepository extends JpaRepository<JpaRefund, Long>, JpaSpecificationExecutor<JpaRefund> {
    Optional<JpaRefund> findByIdAndPaymentOrderStoreId(Long id, Long storeId);

    Optional<JpaRefund> findByPaymentIdAndIdempotencyKey(Long paymentId, String key);

    boolean existsByPaymentOrderIdAndStatus(Long orderId, RefundStatus status);

    @Query("select coalesce(sum(r.amount),0) from JpaRefund r where r.payment.id = :paymentId and r.status in :statuses")
    BigDecimal sumAmount(@Param("paymentId") Long paymentId, @Param("statuses") Collection<RefundStatus> statuses);

    @Query("select r.payment.order.id from JpaRefund r where r.id = :id and r.payment.order.store.id = :storeId")
    Optional<Long> findOrderId(@Param("id") Long id, @Param("storeId") Long storeId);
}
