package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaPurchaseOrder;

public interface JpaPurchaseOrdersRepository extends JpaRepository<JpaPurchaseOrder, Long> {
    boolean existsByPurchaseCodeIgnoreCase(String code);
}

