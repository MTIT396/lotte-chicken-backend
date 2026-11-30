package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaStoreMenuItemsRepository;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreMenuProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreProvider;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultStoreMenuProvider implements IStoreMenuProvider {
    private final JpaStoreMenuItemsRepository repository;
    private final IStoreProvider storeProvider;

    @Override
    public List<JpaStoreMenuItem> getMenu(Long storeId, Boolean available) {
        storeProvider.getStoreById(storeId);
        return repository.findMenu(storeId, available, GeneralStatus.ACTIVE);
    }
}

