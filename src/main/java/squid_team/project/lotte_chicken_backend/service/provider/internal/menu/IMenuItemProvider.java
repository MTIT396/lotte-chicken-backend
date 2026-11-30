package squid_team.project.lotte_chicken_backend.service.provider.internal.menu;

import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.model.menu.JpaMenuItem;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

public interface IMenuItemProvider {
    JpaMenuItem getById(Long id);

    Page<JpaMenuItem> findAll(Pageable pageable, String keyword, GeneralStatus status, Long categoryId);
}

