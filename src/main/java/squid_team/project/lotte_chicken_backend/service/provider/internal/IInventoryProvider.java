package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.JpaInventoryTransaction;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;

import java.math.BigDecimal;
import java.util.List;

public interface IInventoryProvider {
    List<JpaIngredient> ingredients(Long ingredientId);

    BigDecimal remaining(Long storeId, Long ingredientId);

    void requireStore(Long storeId);

    Page<JpaInventoryTransaction> transactions(Long storeId, Pageable pageable);
}
