package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;

public interface IPermissionProcessor {
    JpaPermission create(PermissionDto request);

    JpaPermission update(Long id, PermissionDto request);

    JpaPermission deactivate(Long id);

}

