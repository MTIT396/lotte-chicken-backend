package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaPurchaseOrderItem;

public interface JpaPurchaseOrderItemsRepository extends JpaRepository<JpaPurchaseOrderItem, Long> {
}

