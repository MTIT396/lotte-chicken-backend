package squid_team.project.lotte_chicken_backend.service.provider.internal;

import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

import java.util.List;

public interface IEmployeeProvider {
    JpaEmployee getUserDataByEmail(String email);

    PageableObject<List<JpaEmployee>> getAllEmployees(
            Pageable pageable, Long storeId, EmployeeStatus status, String keyword
    );

    JpaEmployee getEmployeeById(Long id);
}
