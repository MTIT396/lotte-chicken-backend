package squid_team.project.lotte_chicken_backend.service.mapper.menu;

import org.mapstruct.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;

@Mapper(componentModel = "spring")
public interface MenuRecipeServiceMapper {
    @Mapping(target = "menuItemId", source = "menuItem.id")
    @Mapping(target = "items", ignore = true)
    MenuItemRecipeDto toDto(JpaRecipe recipe);

    @Mapping(target = "ingredientId", source = "ingredient.id")
    @Mapping(target = "ingredientCode", source = "ingredient.ingredientCode")
    @Mapping(target = "ingredientName", source = "ingredient.name")
    @Mapping(target = "ingredientStatus", source = "ingredient.status")
    @Mapping(target = "baseUnitId", source = "ingredient.baseUnit.id")
    @Mapping(target = "unitCode", source = "ingredient.baseUnit.unitCode")
    @Mapping(target = "unitName", source = "ingredient.baseUnit.name")
    @Mapping(target = "unitType", source = "ingredient.baseUnit.unitType")
    RecipeItemDto toDto(JpaRecipeItem item);
}

