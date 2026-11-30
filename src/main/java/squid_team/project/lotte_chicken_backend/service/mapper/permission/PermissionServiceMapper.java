package squid_team.project.lotte_chicken_backend.service.mapper.permission;

import org.mapstruct.*;

import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.JpaPermission;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;

@Mapper(componentModel = "spring")
public interface PermissionServiceMapper {
    PermissionDto toDto(JpaPermission entity);

    List<PermissionDto> toDto(List<JpaPermission> entities);
}

