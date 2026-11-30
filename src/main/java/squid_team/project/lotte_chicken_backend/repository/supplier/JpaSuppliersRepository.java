package squid_team.project.lotte_chicken_backend.repository.supplier;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.supplier.JpaSupplier;

public interface JpaSuppliersRepository extends JpaRepository<JpaSupplier, Long>, JpaSpecificationExecutor<JpaSupplier> {
    boolean existsBySupplierCodeIgnoreCase(String code);

    boolean existsBySupplierCodeIgnoreCaseAndIdNot(String code, Long id);
}

