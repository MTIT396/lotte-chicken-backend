package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.PageRequest;
import squid_team.project.lotte_chicken_backend.repository.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.RecipeStatus;
import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuItemRecipeDto;
import squid_team.project.lotte_chicken_backend.service.mapper.menu.MenuRecipeServiceMapper;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuItemProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuRecipeProvider;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DefaultMenuRecipeProvider implements IMenuRecipeProvider {
    private final IMenuItemProvider itemProvider;
    private final JpaRecipesRepository recipes;
    private final JpaRecipeItemsRepository recipeItems;
    private final MenuRecipeServiceMapper mapper;

    @Override
    public MenuItemRecipeDto getRecipe(Long menuItemId) {
        itemProvider.getById(menuItemId);
        var recipe = recipes.findEffective(menuItemId, RecipeStatus.ACTIVE, LocalDateTime.now(), PageRequest.of(0, 1))
                .stream().findFirst().orElseThrow(() -> new ResourceNotFound("Món ăn chưa có công thức đang có hiệu lực"));
        var result = mapper.toDto(recipe);
        result.setItems(recipeItems.findRecipeItems(recipe.getId()).stream().map(mapper::toDto).toList());
        return result;
    }
}

