package squid_team.project.lotte_chicken_backend.controller.mapper.menu;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.menu.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;

@Mapper(componentModel = "spring")
public interface MenuRecipeControllerMapper {
    MenuItemRecipeResponse toResponse(MenuItemRecipeDto dto);

    RecipeItemResponse toResponse(RecipeItemDto dto);
}

