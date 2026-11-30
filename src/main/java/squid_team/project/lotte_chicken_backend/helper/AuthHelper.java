package squid_team.project.lotte_chicken_backend.helper;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.AuthenticationFailedException;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.util.ParseObject;


@Component
@RequiredArgsConstructor
@Slf4j(topic = "AUTH-HELPER")
public class AuthHelper {
    public EmployeeDto getEmployee() {
        var principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        var employeeData = ParseObject.parse(principal, EmployeeDto.class);
        log.info("Get employee: {}", employeeData);
        if (employeeData.getStatus() == EmployeeStatus.INACTIVE || employeeData.getStatus() == EmployeeStatus.SUSPENDED) {
            throw new AuthenticationFailedException("Employee is not active.");
        }
        return employeeData;
    }
}
