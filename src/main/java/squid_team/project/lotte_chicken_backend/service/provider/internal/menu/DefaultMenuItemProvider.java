package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.menu.JpaMenuItemsRepository;
import squid_team.project.lotte_chicken_backend.repository.SearchSpecifications;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import org.springframework.data.jpa.domain.Specification;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IMenuItemProvider;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultMenuItemProvider implements IMenuItemProvider {
    private final JpaMenuItemsRepository repository;

    @Override
    public JpaMenuItem getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFound("Món ăn không tồn tại"));
    }

    @Override
    public Page<JpaMenuItem> findAll(Pageable pageable, String keyword, GeneralStatus status, Long categoryId) {
        Specification<JpaMenuItem> filters = SearchSpecifications.filters(keyword, status, Map.of(), "itemCode", "name");
        if (categoryId != null)
            filters = filters.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        return repository.findAll(filters, pageable);
    }
}

