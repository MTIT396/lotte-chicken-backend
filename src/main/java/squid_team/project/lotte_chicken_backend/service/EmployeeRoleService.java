package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeRoleDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.UpdateEmployeeRolesRequestDto;
import squid_team.project.lotte_chicken_backend.service.mapper.employee.EmployeeRoleServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IEmployeeRoleProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IEmployeeRoleProvider;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeRoleService {

    private final EmployeeRoleServiceMapper mapper;
    private final IEmployeeRoleProvider provider;
    private final IEmployeeRoleProcessor processor;

    @Transactional(readOnly = true)
    public List<EmployeeRoleDto> getEmployeeRoles(Long employeeId) {
        return mapper.toDto(provider.getEmployeeRoles(employeeId));
    }

    @Transactional
    public List<EmployeeRoleDto> replaceEmployeeRoles(
            Long employeeId,
            UpdateEmployeeRolesRequestDto request) {
        return mapper.toDto(
                processor.replaceEmployeeRoles(employeeId, request.getRoleIds())
        );
    }
}
