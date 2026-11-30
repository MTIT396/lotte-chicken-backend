package squid_team.project.lotte_chicken_backend.service.processor.internal.permission;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IPermissionProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IPermissionProvider;
import squid_team.project.lotte_chicken_backend.exception.*;

@Component
@RequiredArgsConstructor
@Transactional
public class DefaultPermissionProcessor implements IPermissionProcessor {
    private final JpaPermissionsRepository repository;
    private final IPermissionProvider provider;

    public JpaPermission create(PermissionDto request) {
        String code = request.getPermissionCode().trim();
        if (repository.existsByPermissionCodeIgnoreCase(code))
            throw new DuplicateDataException("Permission đã tồn tại");
        var entity = new JpaPermission();
        entity.setPermissionCode(request.getPermissionCode().trim());
        entity.setName(request.getName().trim());
        entity.setModule(request.getModule().trim());
        entity.setDescription(request.getDescription());
        entity.setStatus(GeneralStatus.ACTIVE);
        return repository.save(entity);
    }

    public JpaPermission update(Long id, PermissionDto request) {
        var entity = provider.getById(id);
        if (request.getPermissionCode() == null && request.getName() == null && request.getModule() == null && request.getDescription() == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (request.getPermissionCode() != null && repository.existsByPermissionCodeIgnoreCaseAndIdNot(request.getPermissionCode().trim(), id))
            throw new DuplicateDataException("Permission đã tồn tại");
        if (request.getPermissionCode() != null) entity.setPermissionCode(request.getPermissionCode().trim());
        if (request.getName() != null) entity.setName(request.getName().trim());
        if (request.getModule() != null) entity.setModule(request.getModule().trim());
        if (request.getDescription() != null) entity.setDescription(request.getDescription().trim());
        return repository.save(entity);
    }

    public JpaPermission deactivate(Long id) {
        var entity = provider.getById(id);
        entity.setStatus(GeneralStatus.INACTIVE);
        return repository.save(entity);
    }

}

