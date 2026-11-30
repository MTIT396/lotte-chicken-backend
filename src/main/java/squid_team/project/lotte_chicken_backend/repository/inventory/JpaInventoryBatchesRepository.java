package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryBatch;

import java.math.BigDecimal;
import java.util.*;

public interface JpaInventoryBatchesRepository extends JpaRepository<JpaInventoryBatch, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from JpaInventoryBatch b join fetch b.ingredient i where b.store.id=:storeId and b.ingredient.id=:ingredientId and b.remainingQuantity>0 order by b.receivedAt asc,b.id asc")
    List<JpaInventoryBatch> findAvailable(@Param("storeId") Long storeId, @Param("ingredientId") Long ingredientId);

    @Query("select coalesce(sum(b.remainingQuantity),0) from JpaInventoryBatch b where b.store.id=:storeId and b.ingredient.id=:ingredientId")
    BigDecimal sumRemaining(@Param("storeId") Long storeId, @Param("ingredientId") Long ingredientId);
}

