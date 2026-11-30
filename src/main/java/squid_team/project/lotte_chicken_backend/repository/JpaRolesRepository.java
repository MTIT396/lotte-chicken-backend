package squid_team.project.lotte_chicken_backend.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.util.*;

public interface JpaRolesRepository extends JpaRepository<JpaRoles, Long>, JpaSpecificationExecutor<JpaRoles> {
    boolean existsByNameIgnoreCase(String value);

    boolean existsByNameIgnoreCaseAndIdNot(String value, Long id);

    Optional<JpaRoles> findByName(String name);

    default Page<JpaRoles> search(String keyword, GeneralStatus status, Pageable pageable) {
        var exact = new HashMap<String, Object>();

        return findAll(SearchSpecifications.filters(keyword, status, exact, "name"), pageable);
    }

}
