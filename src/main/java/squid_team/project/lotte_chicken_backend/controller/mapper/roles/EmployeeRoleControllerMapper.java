package squid_team.project.lotte_chicken_backend.controller.mapper.roles;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.controller.dto.roles.EmployeeRoleResponse;
import squid_team.project.lotte_chicken_backend.controller.dto.store.UpdateEmployeeRolesRequest;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeRoleDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.UpdateEmployeeRolesRequestDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeRoleControllerMapper {
    UpdateEmployeeRolesRequestDto toDto(UpdateEmployeeRolesRequest request);

    EmployeeRoleResponse toResponse(EmployeeRoleDto role);

    List<EmployeeRoleResponse> toResponse(List<EmployeeRoleDto> roles);
}
