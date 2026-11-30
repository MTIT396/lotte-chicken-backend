package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.repository.model.JpaRoles;

import java.util.List;
import java.util.Set;

public interface IEmployeeRoleProcessor {
    List<JpaRoles> replaceEmployeeRoles(Long employeeId, Set<Long> roleIds);
}
