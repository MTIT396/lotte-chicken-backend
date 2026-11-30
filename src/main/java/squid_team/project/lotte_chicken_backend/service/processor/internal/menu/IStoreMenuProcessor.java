package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.service.dto.menu.StoreMenuItemDto;

public interface IStoreMenuProcessor {
    JpaStoreMenuItem upsert(Long storeId, Long menuItemId, StoreMenuItemDto request);
}

