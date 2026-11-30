package squid_team.project.lotte_chicken_backend.controller.mapper.roles;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.CreateRoleRequest;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.RoleResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.UpdateRoleRequest;
import squid_team.project.lotte_chicken_backend.controller.mapper.permissions.PermissionControllerMapper;
import squid_team.project.lotte_chicken_backend.service.dto.role.RoleDto;

@Mapper(componentModel = "spring", uses = PermissionControllerMapper.class)
public interface RoleControllerMapper {
    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    @org.mapstruct.Mapping(target = "permissions", ignore = true)
    RoleDto toDto(CreateRoleRequest request);

    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "status", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    @org.mapstruct.Mapping(target = "permissions", ignore = true)
    RoleDto toDto(UpdateRoleRequest request);

    RoleResponse toResponse(RoleDto dto);
}

