package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuCategory;
import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuCategoryDto;

public interface IMenuCategoryProcessor {
    JpaMenuCategory create(MenuCategoryDto request);

    JpaMenuCategory update(Long id, MenuCategoryDto request);

    JpaMenuCategory deactivate(Long id);
}

