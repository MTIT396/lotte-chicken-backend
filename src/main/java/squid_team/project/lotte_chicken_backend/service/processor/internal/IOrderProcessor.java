package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;
import squid_team.project.lotte_chicken_backend.service.OrderService.ItemIn;

import java.math.BigDecimal;
import java.util.List;

public interface IOrderProcessor {
    JpaOrder create(JpaEmployee actor, Long customerId, String note, BigDecimal discount, List<ItemIn> items);

    JpaOrder add(Long id, JpaEmployee actor, ItemIn item);

    JpaOrder update(Long id, Long itemId, JpaEmployee actor, Integer quantity, BigDecimal discount);

    JpaOrder remove(Long id, Long itemId, JpaEmployee actor);

    JpaOrder confirm(Long id, JpaEmployee actor);

    JpaOrder pay(Long id, JpaEmployee actor, BigDecimal cashReceived);

    JpaOrder cancel(Long id, JpaEmployee actor, String reason);

    JpaPreparationTask start(Long id, JpaEmployee actor);

    JpaPreparationTask complete(Long id, JpaEmployee actor);
}
