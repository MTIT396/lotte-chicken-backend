package squid_team.project.lotte_chicken_backend.service.mapper.employee;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Builder;
import org.springframework.util.StringUtils;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeeServiceMapper {

    // ENTITY -> DTO
    EmployeeDto toDto(JpaEmployee employee);

    default List<EmployeeDto> toDto(List<JpaEmployee> employees) {
        if (employees == null) {
            return Collections.emptyList();
        }

        return employees.stream()
                .map(this::toDto)
                .toList();
    }

    // DTO -> ENTITY
    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    JpaEmployee toJpa(EmployeeDto request);

    // PARTIAL UPDATE
    default JpaEmployee merge(JpaEmployee employee, EmployeeDto dto) {

        if (employee == null || dto == null) {
            return employee;
        }

        if (StringUtils.hasText(dto.getFullName())) {
            employee.setFullName(dto.getFullName().trim());
        }

        if (StringUtils.hasText(dto.getEmail())) {
            employee.setEmail(dto.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        }

        if (dto.getPhone() != null) {
            employee.setPhone(
                    StringUtils.hasText(dto.getPhone())
                            ? dto.getPhone().trim()
                            : null
            );
        }

        return employee;
    }
}