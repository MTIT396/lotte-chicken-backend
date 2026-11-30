package squid_team.project.lotte_chicken_backend.service.provider.internal.supplier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.supplier.JpaSuppliersRepository;
import squid_team.project.lotte_chicken_backend.repository.SearchSpecifications;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;
import squid_team.project.lotte_chicken_backend.service.provider.internal.ISupplierProvider;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultSupplierProvider implements ISupplierProvider {
    private final JpaSuppliersRepository repository;

    public Page<JpaSupplier> findAll(Pageable p, String k, GeneralStatus s) {
        return repository.findAll(SearchSpecifications.filters(k, s, Map.of(), "supplierCode", "name", "phone", "email"), p);
    }

    public JpaSupplier getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFound("Nhà cung cấp không tồn tại"));
    }
}
