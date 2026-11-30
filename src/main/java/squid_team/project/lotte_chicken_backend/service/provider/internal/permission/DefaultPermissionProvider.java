package squid_team.project.lotte_chicken_backend.service.provider.internal.permission;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.*;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPermissionProvider;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultPermissionProvider implements IPermissionProvider {
    private final JpaPermissionsRepository repository;

    public JpaPermission getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFound("Permission không tồn tại"));
    }

    public Page<JpaPermission> search(Pageable pageable, String keyword, GeneralStatus status, String module) {
        return repository.search(keyword == null || keyword.isBlank() ? null : keyword.trim(), status, module == null || module.isBlank() ? null : module.trim(), pageable);
    }

    public List<String> getModules() {
        return repository.findModules();
    }
}

