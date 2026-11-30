package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryTransactionItem;

public interface JpaInventoryTransactionItemsRepository extends JpaRepository<JpaInventoryTransactionItem, Long> {
}

