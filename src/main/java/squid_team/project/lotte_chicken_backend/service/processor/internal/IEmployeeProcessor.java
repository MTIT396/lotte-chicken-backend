package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.dto.employee.CreateEmployeeRequestDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;

public interface IEmployeeProcessor {
    JpaEmployee createNewEmployee(CreateEmployeeRequestDto request);

    JpaEmployee updateEmployee(EmployeeDto newEmployeeData, Long employeeId);

    JpaEmployee updateEmployeeStatus(Long employeeId, EmployeeStatus status);

    void deleteEmployee(Long employeeId);
}
