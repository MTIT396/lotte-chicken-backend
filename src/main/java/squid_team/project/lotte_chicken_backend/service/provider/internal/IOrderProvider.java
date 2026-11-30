package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.order.*;

import java.util.List;

public interface IOrderProvider {
    JpaEmployee actor(Long employeeId, String permission);

    JpaOrder get(Long id, Long storeId);

    Page<JpaOrder> list(Long storeId, OrderStatus status, String orderCode, Pageable pageable);

    List<JpaStoreMenuItem> menu(Long storeId);

    Page<JpaPreparationTask> tasks(Long storeId, PreparationStatus status, Pageable pageable);
}
