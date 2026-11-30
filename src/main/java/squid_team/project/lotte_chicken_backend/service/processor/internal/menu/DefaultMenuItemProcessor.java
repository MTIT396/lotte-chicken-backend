package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaMenuItemsRepository;
import squid_team.project.lotte_chicken_backend.repository.model.menu.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuItemDto;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IMenuItemProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuCategoryProvider;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuItemProvider;
import squid_team.project.lotte_chicken_backend.exception.DuplicateDataException;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DefaultMenuItemProcessor implements IMenuItemProcessor {
    private final JpaMenuItemsRepository repository;
    private final IMenuItemProvider provider;
    private final IMenuCategoryProvider categoryProvider;

    @Override
    public JpaMenuItem create(MenuItemDto request) {
        var category = activeCategory(request.getCategoryId());
        String code = normalizeCode(request.getItemCode());
        if (repository.existsByItemCodeIgnoreCase(code))
            throw new DuplicateDataException("Mã món ăn đã tồn tại");
        var item = new JpaMenuItem();
        item.setCategory(category);
        item.setItemCode(code);
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setImageUrl(request.getImageUrl());
        item.setStatus(GeneralStatus.ACTIVE);
        return repository.save(item);
    }

    @Override
    public JpaMenuItem update(Long id, MenuItemDto request) {
        var item = provider.getById(id);
        if (request.getCategoryId() == null && request.getItemCode() == null && request.getName() == null
                && request.getDescription() == null && request.getImageUrl() == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (request.getCategoryId() != null) item.setCategory(activeCategory(request.getCategoryId()));
        if (request.getItemCode() != null) {
            String code = normalizeCode(request.getItemCode());
            if (repository.existsByItemCodeIgnoreCaseAndIdNot(code, id))
                throw new DuplicateDataException("Mã món ăn đã tồn tại");
            item.setItemCode(code);
        }
        if (request.getName() != null) item.setName(request.getName().trim());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getImageUrl() != null) item.setImageUrl(request.getImageUrl());
        return repository.save(item);
    }

    @Override
    public JpaMenuItem updateStatus(Long id, GeneralStatus status) {
        if (status == null) throw new IllegalArgumentException("Trạng thái không được để trống");
        var item = provider.getById(id);
        if (status == GeneralStatus.ACTIVE) activeCategory(item.getCategory().getId());
        item.setStatus(status);
        return repository.save(item);
    }

    private JpaMenuCategory activeCategory(Long id) {
        var category = categoryProvider.getById(id);
        if (category.getStatus() != GeneralStatus.ACTIVE)
            throw new IllegalArgumentException("Danh mục đã bị vô hiệu hóa");
        return category;
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}

