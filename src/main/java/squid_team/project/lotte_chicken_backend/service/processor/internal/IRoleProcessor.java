package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;

import java.util.Set;

public interface IRoleProcessor {
    JpaRoles create(RoleDto request);

    JpaRoles update(Long id, RoleDto request);

    JpaRoles deactivate(Long id);

    JpaRoles replacePermissions(Long id, Set<Long> permissionIds);
}

