package squid_team.project.lotte_chicken_backend.repository.inventory;

import org.springframework.data.jpa.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaIngredient;

public interface JpaIngredientsRepository extends JpaRepository<JpaIngredient, Long>, JpaSpecificationExecutor<JpaIngredient> {
    boolean existsByIngredientCodeIgnoreCase(String code);

    boolean existsByIngredientCodeIgnoreCaseAndIdNot(String code, Long id);
}

