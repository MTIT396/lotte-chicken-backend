package squid_team.project.lotte_chicken_backend.repository.menu;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuCategory;

public interface JpaMenuCategoriesRepository extends JpaRepository<JpaMenuCategory, Long>, JpaSpecificationExecutor<JpaMenuCategory> {
}


