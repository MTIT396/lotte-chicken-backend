package squid_team.project.lotte_chicken_backend.service.mapper.role;

import org.mapstruct.*;

import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;
import squid_team.project.lotte_chicken_backend.service.mapper.permission.PermissionServiceMapper;

@Mapper(componentModel = "spring", uses = PermissionServiceMapper.class)
public interface RoleServiceMapper {
    RoleDto toDto(JpaRoles entity);

    List<RoleDto> toDto(List<JpaRoles> entities);
}

