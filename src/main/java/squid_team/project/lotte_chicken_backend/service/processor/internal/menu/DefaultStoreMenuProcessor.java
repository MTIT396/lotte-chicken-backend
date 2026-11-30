package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaStoreMenuItemsRepository;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaStoreMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.menu.StoreMenuItemDto;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IStoreMenuProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IStoreProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuItemProvider;

@Component
@RequiredArgsConstructor
public class DefaultStoreMenuProcessor implements IStoreMenuProcessor {
    private final JpaStoreMenuItemsRepository repository;
    private final IStoreProvider storeProvider;
    private final IMenuItemProvider itemProvider;

    @Override
    public JpaStoreMenuItem upsert(Long storeId, Long menuItemId, StoreMenuItemDto request) {
        if (request.getSellingPrice() == null || request.getSellingPrice().signum() < 0
                || request.getSellingPrice().scale() > 2 || request.getSellingPrice().precision() - request.getSellingPrice().scale() > 10
                || request.getIsAvailable() == null)
            throw new IllegalArgumentException("Giá bán hoặc trạng thái bán không hợp lệ");
        var store = storeProvider.getStoreById(storeId);
        var item = itemProvider.getById(menuItemId);
        if (Boolean.TRUE.equals(request.getIsAvailable()) && (store.getStatus() != GeneralStatus.ACTIVE
                || item.getStatus() != GeneralStatus.ACTIVE || item.getCategory().getStatus() != GeneralStatus.ACTIVE))
            throw new IllegalArgumentException("Chỉ mở bán món ăn, danh mục và chi nhánh đang hoạt động");
        var config = repository.findByStoreIdAndMenuItemId(storeId, menuItemId).orElseGet(JpaStoreMenuItem::new);
        config.setStore(store);
        config.setMenuItem(item);
        config.setSellingPrice(request.getSellingPrice());
        config.setIsAvailable(request.getIsAvailable());
        return repository.save(config);
    }
}

