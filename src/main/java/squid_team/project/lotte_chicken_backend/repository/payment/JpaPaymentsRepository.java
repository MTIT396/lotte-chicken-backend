package squid_team.project.lotte_chicken_backend.repository.payment;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.payment.*;

import java.util.Collection;
import java.util.Optional;

public interface JpaPaymentsRepository extends JpaRepository<JpaPayment, Long>, JpaSpecificationExecutor<JpaPayment> {
    Optional<JpaPayment> findByIdAndOrderStoreId(Long id, Long storeId);

    Optional<JpaPayment> findByOrderIdAndIdempotencyKey(Long orderId, String key);

    Optional<JpaPayment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);

    boolean existsByOrderIdAndStatusIn(Long orderId, Collection<PaymentStatus> statuses);

    @Query("select p.order.id from JpaPayment p where p.id = :id and p.order.store.id = :storeId")
    Optional<Long> findOrderId(@Param("id") Long id, @Param("storeId") Long storeId);
}
