package squid_team.project.lotte_chicken_backend.service.mapper.menu;

import org.mapstruct.*;
import squid_team.project.lotte_chicken_backend.service.dto.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Mapper(componentModel = "spring")
public interface MenuServiceMapper {
    MenuCategoryDto toDto(JpaMenuCategory category);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    MenuItemDto toDto(JpaMenuItem item);

    @Mapping(target = "storeId", source = "store.id")
    @Mapping(target = "menuItemId", source = "menuItem.id")
    @Mapping(target = "categoryId", source = "menuItem.category.id")
    @Mapping(target = "categoryName", source = "menuItem.category.name")
    @Mapping(target = "itemCode", source = "menuItem.itemCode")
    @Mapping(target = "name", source = "menuItem.name")
    @Mapping(target = "description", source = "menuItem.description")
    @Mapping(target = "imageUrl", source = "menuItem.imageUrl")
    @Mapping(target = "status", source = "menuItem.status")
    @Mapping(target = "categoryStatus", source = "menuItem.category.status")
    @Mapping(target = "storeStatus", source = "store.status")
    @Mapping(target = "available", expression = "java(isAvailable(item))")
    StoreMenuItemDto toDto(JpaStoreMenuItem item);

    default boolean isAvailable(JpaStoreMenuItem item) {
        return Boolean.TRUE.equals(item.getIsAvailable())
                && item.getStore().getStatus() == GeneralStatus.ACTIVE
                && item.getMenuItem().getStatus() == GeneralStatus.ACTIVE
                && item.getMenuItem().getCategory().getStatus() == GeneralStatus.ACTIVE;
    }
}

