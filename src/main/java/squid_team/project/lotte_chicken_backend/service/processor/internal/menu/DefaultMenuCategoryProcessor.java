package squid_team.project.lotte_chicken_backend.service.processor.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaMenuCategoriesRepository;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuCategory;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.menu.MenuCategoryDto;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IMenuCategoryProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuCategoryProvider;

@Component
@RequiredArgsConstructor
public class DefaultMenuCategoryProcessor implements IMenuCategoryProcessor {
    private final JpaMenuCategoriesRepository repository;
    private final IMenuCategoryProvider provider;

    @Override
    public JpaMenuCategory create(MenuCategoryDto request) {
        var category = new JpaMenuCategory();
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setStatus(GeneralStatus.ACTIVE);
        return repository.save(category);
    }

    @Override
    public JpaMenuCategory update(Long id, MenuCategoryDto request) {
        var category = provider.getById(id);
        if (request.getName() == null && request.getDescription() == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (request.getName() != null) category.setName(request.getName().trim());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        return repository.save(category);
    }

    @Override
    public JpaMenuCategory deactivate(Long id) {
        var category = provider.getById(id);
        category.setStatus(GeneralStatus.INACTIVE);
        return repository.save(category);
    }
}

