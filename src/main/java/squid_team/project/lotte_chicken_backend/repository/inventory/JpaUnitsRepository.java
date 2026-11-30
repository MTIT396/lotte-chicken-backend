package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaUnit;

public interface JpaUnitsRepository extends JpaRepository<JpaUnit, Long> {
}

