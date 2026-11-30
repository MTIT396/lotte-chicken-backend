package squid_team.project.lotte_chicken_backend.service.provider.internal.employee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IEmployeeProvider;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-EMPLOYEE-PROVIDER")
public class DefaultEmployeeProvider implements IEmployeeProvider {
    private final JpaEmployeesRepository jpaEmployeesRepository;

    @Override
    public JpaEmployee getUserDataByEmail(String email) {
        var data = jpaEmployeesRepository.findByEmailIgnoreCase(email.trim());
        if (data.isEmpty()) {
            throw new ResourceNotFound("Employee not found.");
        }
        return data.get();
    }

    @Override
    public PageableObject<List<JpaEmployee>> getAllEmployees(
            Pageable pageable, Long storeId, EmployeeStatus status, String keyword) {

        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        var page = jpaEmployeesRepository.search(storeId, status, normalizedKeyword, pageable);

        return PageableObject.<List<JpaEmployee>>builder()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPage(page.getTotalPages())
                .currentPage(page.getNumber())
                .build();
    }

    @Override
    public JpaEmployee getEmployeeById(Long id) {
        return jpaEmployeesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));
    }
}
