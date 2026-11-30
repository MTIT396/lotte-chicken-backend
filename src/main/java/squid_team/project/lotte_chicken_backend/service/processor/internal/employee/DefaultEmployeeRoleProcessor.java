package squid_team.project.lotte_chicken_backend.service.processor.internal.employee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.JpaRolesRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IEmployeeRoleProcessor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-EMPLOYEE-ROLE-PROCESSOR")
public class DefaultEmployeeRoleProcessor implements IEmployeeRoleProcessor {

    private final JpaEmployeesRepository employeeRepository;
    private final JpaRolesRepository roleRepository;

    @Override
    @Transactional
    public List<JpaRoles> replaceEmployeeRoles(Long employeeId, Set<Long> roleIds) {
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));

        var roles = roleRepository.findAllById(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new ResourceNotFound("Một hoặc nhiều role không tồn tại");
        }

        if (roles.stream().anyMatch(role -> role.getStatus() != squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus.ACTIVE)) {
            throw new IllegalArgumentException("Không thể gán role đang INACTIVE");
        }
        employee.setRoles(new HashSet<>(roles));
        employeeRepository.save(employee);

        log.info("Updated roles for employeeId={}, roleCount={}", employeeId, roles.size());
        return List.copyOf(roles);
    }
}
