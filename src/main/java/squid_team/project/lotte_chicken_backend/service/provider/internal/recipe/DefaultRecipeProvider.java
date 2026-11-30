package squid_team.project.lotte_chicken_backend.service.provider.internal.recipe;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.exception.*;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.supplier.*;
import squid_team.project.lotte_chicken_backend.repository.recipe.*;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.inventory.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.*;

import java.time.LocalDateTime;
import java.util.*;

import squid_team.project.lotte_chicken_backend.service.provider.internal.IRecipeProvider;

@Component
@RequiredArgsConstructor
public class DefaultRecipeProvider implements IRecipeProvider {
    private final JpaRecipeCrudRepository recipes;
    private final JpaRecipeItemCrudRepository items;

    public Page<JpaRecipe> findAll(Pageable pageable) {
        return recipes.findAll(pageable);
    }

    public JpaRecipe getById(Long id) {
        return recipes.findById(id).orElseThrow(() -> new ResourceNotFound("Công thức không tồn tại"));
    }

    public JpaRecipe findEffective(Long menuItemId) {
        return recipes.findEffective(menuItemId, RecipeStatus.ACTIVE, LocalDateTime.now(), PageRequest.of(0, 1)).stream().findFirst().orElseThrow(() -> new ResourceNotFound("Món ăn chưa có công thức đang có hiệu lực"));
    }

    public List<JpaRecipeItem> getItems(Long recipeId) {
        return items.findByRecipeId(recipeId);
    }
}
