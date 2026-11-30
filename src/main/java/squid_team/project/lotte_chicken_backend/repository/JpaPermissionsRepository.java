package squid_team.project.lotte_chicken_backend.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.util.*;

public interface JpaPermissionsRepository extends JpaRepository<JpaPermission, Long>, JpaSpecificationExecutor<JpaPermission> {
    boolean existsByPermissionCodeIgnoreCase(String value);

    boolean existsByPermissionCodeIgnoreCaseAndIdNot(String value, Long id);

    default Page<JpaPermission> search(String keyword, GeneralStatus status, String module, Pageable pageable) {
        var exact = new HashMap<String, Object>();
        exact.put("module", module);
        return findAll(SearchSpecifications.filters(keyword, status, exact, "permissionCode", "name"), pageable);
    }

    @Query(value = "SELECT DISTINCT module FROM permissions WHERE status = 'ACTIVE' ORDER BY module", nativeQuery = true)
    List<String> findModules();
}
