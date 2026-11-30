package squid_team.project.lotte_chicken_backend.controller.mapper.menu;

import org.mapstruct.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;
import squid_team.project.lotte_chicken_backend.controller.dto.menu.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MenuControllerMapper {
    MenuCategoryDto toDto(CreateMenuCategoryRequest request);

    MenuCategoryDto toDto(UpdateMenuCategoryRequest request);

    MenuItemDto toDto(CreateMenuItemRequest request);

    MenuItemDto toDto(UpdateMenuItemRequest request);

    StoreMenuItemDto toDto(UpdateStoreMenuItemRequest request);

    MenuCategoryResponse toResponse(MenuCategoryDto dto);

    MenuItemResponse toResponse(MenuItemDto dto);

    StoreMenuItemResponse toResponse(StoreMenuItemDto dto);

    List<MenuCategoryResponse> categories(List<MenuCategoryDto> dtos);

    List<MenuItemResponse> items(List<MenuItemDto> dtos);

    List<StoreMenuItemResponse> storeItems(List<StoreMenuItemDto> dtos);
}

