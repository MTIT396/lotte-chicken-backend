package squid_team.project.lotte_chicken_backend.service.provider.internal;

import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;

public interface IStoreMenuProvider {
    List<JpaStoreMenuItem> getMenu(Long storeId, Boolean available);
}

