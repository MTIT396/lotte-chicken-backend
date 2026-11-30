package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

public interface IRoleProvider {
    JpaRoles getById(Long id);

    Page<JpaRoles> search(Pageable pageable, String keyword, GeneralStatus status);

}

