package squid_team.project.lotte_chicken_backend.service.mapper.employee;

import org.mapstruct.Mapper;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeRoleDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeRoleServiceMapper {
    EmployeeRoleDto toDto(JpaRoles role);

    List<EmployeeRoleDto> toDto(List<JpaRoles> roles);
}
