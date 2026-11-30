package squid_team.project.lotte_chicken_backend.service.provider.internal.ingredient;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.SearchSpecifications;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IIngredientProvider;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultIngredientProvider implements IIngredientProvider {
    private final JpaIngredientsRepository ingredients;
    private final JpaUnitsRepository units;

    public Page<JpaIngredient> findAll(Pageable p, String k, GeneralStatus s) {
        return ingredients.findAll(SearchSpecifications.filters(k, s, Map.of(), "ingredientCode", "name"), p);
    }

    public JpaIngredient getById(Long id) {
        return ingredients.findById(id).orElseThrow(() -> new ResourceNotFound("Nguyên liệu không tồn tại"));
    }

    public JpaUnit getUnit(Long id) {
        return units.findById(id).orElseThrow(() -> new ResourceNotFound("Đơn vị không tồn tại"));
    }
}
