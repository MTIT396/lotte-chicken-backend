package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuItemRecipeDto;

public interface IMenuRecipeProvider {
    MenuItemRecipeDto getRecipe(Long menuItemId);
}

