package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuItemDto;

public interface IMenuItemProcessor {
    JpaMenuItem create(MenuItemDto request);

    JpaMenuItem update(Long id, MenuItemDto request);

    JpaMenuItem updateStatus(Long id, GeneralStatus status);
}

