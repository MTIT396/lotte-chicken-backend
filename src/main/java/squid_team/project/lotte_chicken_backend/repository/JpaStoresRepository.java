package squid_team.project.lotte_chicken_backend.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaStore;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

import java.util.*;

public interface JpaStoresRepository extends JpaRepository<JpaStore, Long>, JpaSpecificationExecutor<JpaStore> {
    boolean existsByStoreCodeIgnoreCase(String value);

    boolean existsByStoreCodeIgnoreCaseAndIdNot(String value, Long id);

    default Page<JpaStore> search(String keyword, GeneralStatus status, Pageable pageable) {
        var exact = new HashMap<String, Object>();

        return findAll(SearchSpecifications.filters(keyword, status, exact, "storeCode", "name"), pageable);
    }

}
