package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

public interface ISupplierProvider {
    Page<JpaSupplier> findAll(Pageable pageable, String keyword, GeneralStatus status);

    JpaSupplier getById(Long id);
}
