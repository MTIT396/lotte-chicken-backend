package squid_team.project.lotte_chicken_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import squid_team.project.lotte_chicken_backend.common.web.response.PageableObject;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.dto.employee.CreateEmployeeRequestDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.service.mapper.employee.EmployeeServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IEmployeeProcessor;
import squid_team.project.lotte_chicken_backend.service.provider.internal.IEmployeeProvider;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-USER")
public class EmployeeService {
    private final EmployeeServiceMapper mapper;
    private final IEmployeeProvider provider;
    private final IEmployeeProcessor processor;

    public EmployeeDto getUserDataByEmail(String email) {
        log.info("Get user data by email: {}", email);
        var data = provider.getUserDataByEmail(email);
        return mapper.toDto(data);
    }

    @Transactional
    public EmployeeDto createNewEmployee(CreateEmployeeRequestDto request) {
        return mapper.toDto(processor.createNewEmployee(request));
    }

    public PageableObject<List<EmployeeDto>> getAllEmployees(Pageable pageable, Long storeId, EmployeeStatus status, String keyword) {
        var data = provider.getAllEmployees(pageable, storeId, status, keyword);
        return PageableObject.<List<EmployeeDto>>builder().
                content(mapper.toDto(data.getContent())).
                totalElements(data.getTotalElements()).
                totalPage(data.getTotalPage()).
                currentPage(data.getCurrentPage())
                .build();
    }

    public EmployeeDto getEmployeeById(Long id) {
        return mapper.toDto(provider.getEmployeeById(id));
    }

    @Transactional
    public EmployeeDto updateEmployee(EmployeeDto request, Long id) {
        return mapper.toDto(processor.updateEmployee(request, id));
    }

    @Transactional
    public EmployeeDto updateEmployeeStatus(Long id, EmployeeStatus status) {
        return mapper.toDto(processor.updateEmployeeStatus(id, status));
    }

    @Transactional
    public void deleteEmployee(Long id) {
        processor.deleteEmployee(id);
    }
}
