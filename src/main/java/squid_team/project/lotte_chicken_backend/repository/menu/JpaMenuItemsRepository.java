package squid_team.project.lotte_chicken_backend.repository.menu;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuItem;

public interface JpaMenuItemsRepository extends JpaRepository<JpaMenuItem, Long>, JpaSpecificationExecutor<JpaMenuItem> {
    boolean existsByItemCodeIgnoreCase(String code);

    boolean existsByItemCodeIgnoreCaseAndIdNot(String code, Long id);
}

