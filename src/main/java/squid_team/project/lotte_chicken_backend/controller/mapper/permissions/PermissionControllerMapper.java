package squid_team.project.lotte_chicken_backend.controller.mapper.permissions;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.CreatePermissionRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.PermissionResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.permissions.UpdatePermissionRequest;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;

@Mapper(componentModel = "spring")
public interface PermissionControllerMapper {
    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    PermissionDto toDto(CreatePermissionRequest request);

    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    PermissionDto toDto(UpdatePermissionRequest request);

    PermissionResponse toResponse(PermissionDto dto);
}

