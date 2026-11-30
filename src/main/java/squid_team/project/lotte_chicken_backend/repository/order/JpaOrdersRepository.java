package squid_team.project.lotte_chicken_backend.repository.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.order.JpaOrder;

import java.util.Optional;

public interface JpaOrdersRepository extends JpaRepository<JpaOrder, Long>, JpaSpecificationExecutor<JpaOrder> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from JpaOrder o where o.id = :id and o.store.id = :storeId")
    Optional<JpaOrder> lockById(@Param("id") Long id, @Param("storeId") Long storeId);

    Optional<JpaOrder> findByIdAndStoreId(Long id, Long storeId);
}
