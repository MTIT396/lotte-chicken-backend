package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaMenuCategoriesRepository;
import squid_team.project.lotte_chicken_backend.repository.SearchSpecifications;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuCategory;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuCategoryProvider;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultMenuCategoryProvider implements IMenuCategoryProvider {
    private final JpaMenuCategoriesRepository repository;

    @Override
    public JpaMenuCategory getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFound("Danh mục không tồn tại"));
    }

    @Override
    public Page<JpaMenuCategory> findAll(Pageable pageable, String keyword, GeneralStatus status) {
        return repository.findAll(SearchSpecifications.filters(keyword, status, Map.of(), "name"), pageable);
    }
}

