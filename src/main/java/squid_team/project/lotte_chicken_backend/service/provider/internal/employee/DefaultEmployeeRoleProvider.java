package squid_team.project.lotte_chicken_backend.service.provider.internal.employee;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IEmployeeRoleProvider;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultEmployeeRoleProvider implements IEmployeeRoleProvider {

    private final JpaEmployeesRepository employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<JpaRoles> getEmployeeRoles(Long employeeId) {
        var employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));

        return employee.getRoles().stream()
                .filter(role -> role.getStatus() == squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus.ACTIVE)
                .sorted(Comparator.comparing(JpaRoles::getId))
                .toList();
    }
}
