package squid_team.project.lotte_chicken_backend.repository.order;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.order.JpaPreparationTask;

import java.util.List;
import java.util.Optional;

public interface JpaPreparationTasksRepository extends JpaRepository<JpaPreparationTask, Long>, JpaSpecificationExecutor<JpaPreparationTask> {
    @Query("select t.orderItem.order.id from JpaPreparationTask t where t.id = :id and t.orderItem.order.store.id = :storeId")
    Optional<Long> findOrderId(@Param("id") Long id, @Param("storeId") Long storeId);

    List<JpaPreparationTask> findByOrderItemOrderIdOrderByIdAsc(Long orderId);
}
