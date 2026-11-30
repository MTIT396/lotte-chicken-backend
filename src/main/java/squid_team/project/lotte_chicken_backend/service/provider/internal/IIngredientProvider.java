package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;

public interface IIngredientProvider {
    Page<JpaIngredient> findAll(Pageable p, String k, GeneralStatus s);

    JpaIngredient getById(Long id);

    JpaUnit getUnit(Long id);
}
