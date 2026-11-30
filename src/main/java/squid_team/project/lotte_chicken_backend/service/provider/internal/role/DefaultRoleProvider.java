package squid_team.project.lotte_chicken_backend.service.provider.internal.role;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IRoleProvider;


@Component
@RequiredArgsConstructor
public class DefaultRoleProvider implements IRoleProvider {
    private final JpaRolesRepository repository;

    public JpaRoles getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFound("Role không tồn tại"));
    }

    public Page<JpaRoles> search(Pageable pageable, String keyword, GeneralStatus status) {
        return repository.search(keyword == null || keyword.isBlank() ? null : keyword.trim(), status, pageable);
    }

}

