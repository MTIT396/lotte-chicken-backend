package squid_team.project.lotte_chicken_backend.service.provider.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;

import java.util.List;

public interface IEmployeeRoleProvider {
    List<JpaRoles> getEmployeeRoles(Long employeeId);
}
