package squid_team.project.lotte_chicken_backend.service.processor.internal.role;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.repository.*;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IRoleProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IRoleProvider;
import squid_team.project.lotte_chicken_backend.exception.*;

import java.util.*;

@Component
@RequiredArgsConstructor
@Transactional
public class DefaultRoleProcessor implements IRoleProcessor {
    private final JpaRolesRepository repository;
    private final IRoleProvider provider;
    private final JpaPermissionsRepository permissionRepository;

    public JpaRoles create(RoleDto request) {
        String code = request.getName().trim();
        if (repository.existsByNameIgnoreCase(code)) throw new DuplicateDataException("Role đã tồn tại");
        var entity = new JpaRoles();
        entity.setName(request.getName().trim().toUpperCase(Locale.ROOT));
        entity.setDescription(request.getDescription());
        entity.setStatus(GeneralStatus.ACTIVE);
        return repository.save(entity);
    }

    public JpaRoles update(Long id, RoleDto request) {
        var entity = provider.getById(id);
        if (request.getName() == null && request.getDescription() == null)
            throw new IllegalArgumentException("Vui lòng cung cấp trường cần cập nhật");
        if (request.getName() != null && repository.existsByNameIgnoreCaseAndIdNot(request.getName().trim(), id))
            throw new DuplicateDataException("Role đã tồn tại");
        if (request.getName() != null) entity.setName(request.getName().trim().toUpperCase(Locale.ROOT));
        if (request.getDescription() != null) entity.setDescription(request.getDescription().trim());
        return repository.save(entity);
    }

    public JpaRoles deactivate(Long id) {
        var entity = provider.getById(id);
        entity.setStatus(GeneralStatus.INACTIVE);
        return repository.save(entity);
    }

    public JpaRoles replacePermissions(Long id, Set<Long> permissionIds) {
        var role = provider.getById(id);
        if (role.getStatus() != GeneralStatus.ACTIVE) throw new IllegalArgumentException("Role đang INACTIVE");
        var permissions = permissionRepository.findAllById(permissionIds);
        if (permissions.size() != permissionIds.size())
            throw new ResourceNotFound("Một hoặc nhiều permission không tồn tại");
        if (permissions.stream().anyMatch(p -> p.getStatus() != GeneralStatus.ACTIVE))
            throw new IllegalArgumentException("Không thể gán permission đang INACTIVE");
        role.setPermissions(new HashSet<>(permissions));
        return repository.save(role);
    }
}

