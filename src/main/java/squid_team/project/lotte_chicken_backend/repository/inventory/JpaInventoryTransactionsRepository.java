package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryTransaction;

public interface JpaInventoryTransactionsRepository extends JpaRepository<JpaInventoryTransaction, Long> {
    Page<JpaInventoryTransaction> findByStoreId(Long storeId, Pageable pageable);
}

