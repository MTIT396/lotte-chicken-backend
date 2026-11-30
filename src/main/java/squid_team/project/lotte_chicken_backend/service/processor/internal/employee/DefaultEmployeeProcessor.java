package squid_team.project.lotte_chicken_backend.service.processor.internal.employee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import squid_team.project.lotte_chicken_backend.exception.DuplicateDataException;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.repository.JpaStoresRepository;
import squid_team.project.lotte_chicken_backend.repository.model.JpaEmployee;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;
import squid_team.project.lotte_chicken_backend.service.dto.employee.CreateEmployeeRequestDto;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.service.mapper.employee.EmployeeServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IEmployeeProcessor;


@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-EMPLOYEE-PROCESSOR")
public class DefaultEmployeeProcessor implements IEmployeeProcessor {
    private final JpaEmployeesRepository jpaEmployeesRepository;
    private final JpaStoresRepository jpaStoresRepository;
    private final EmployeeServiceMapper employeeServiceMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public JpaEmployee createNewEmployee(CreateEmployeeRequestDto request) {
        var store = jpaStoresRepository.findById(request.getStoreId())
                .orElseThrow(() -> new ResourceNotFound("Chi nhánh không tồn tại"));

        if (store.getStatus() != squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus.ACTIVE) {
            throw new IllegalArgumentException("Không thể tạo nhân viên thuộc chi nhánh đang INACTIVE");
        }

        if (request.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu tối đa 72 byte UTF-8");
        }
        String employeeCode = request.getEmployeeCode().trim().toUpperCase(java.util.Locale.ROOT);
        String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);

        if (jpaEmployeesRepository.existsEmployeeCodeIgnoreCase(employeeCode)) {
            throw new DuplicateDataException("Mã nhân viên đã tồn tại");
        }
        if (jpaEmployeesRepository.existsEmailIgnoreCase(email)) {
            throw new DuplicateDataException("Email đã tồn tại");
        }

        var employeeDto = EmployeeDto.builder()
                .storeId(request.getStoreId())
                .employeeCode(employeeCode)
                .fullName(request.getFullName().trim())
                .email(email)
                .phone(StringUtils.hasText(request.getPhone()) ? request.getPhone().trim() : null)
                .build();

        var employee = employeeServiceMapper.toJpa(employeeDto);
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setStatus(EmployeeStatus.INACTIVE);

        // Role assignment is intentionally outside Employee CRUD.
        var savedEmployee = jpaEmployeesRepository.save(employee);
        log.info("Created employee successfully, employeeId={}", savedEmployee.getId());
        return savedEmployee;
    }

    @Override
    @Transactional
    public JpaEmployee updateEmployee(EmployeeDto request, Long employeeId) {
        var employee = jpaEmployeesRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));

        if (StringUtils.hasText(request.getEmail())) {
            String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
            if (jpaEmployeesRepository.existsEmailIgnoreCaseAndIdNot(email, employeeId)) {
                throw new DuplicateDataException("Email đã được sử dụng bởi nhân viên khác");
            }
            request.setEmail(email);
        }

        if (!StringUtils.hasText(request.getFullName())
                && !StringUtils.hasText(request.getEmail())
                && request.getPhone() == null) {
            throw new IllegalArgumentException("Vui lòng cung cấp ít nhất một trường cần cập nhật");
        }

        employeeServiceMapper.merge(employee, request);
        return jpaEmployeesRepository.save(employee);
    }

    @Override
    @Transactional
    public JpaEmployee updateEmployeeStatus(Long employeeId, EmployeeStatus status) {
        var employee = jpaEmployeesRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));

        if (status == EmployeeStatus.ACTIVE) {
            var store = jpaStoresRepository.findById(employee.getStoreId())
                    .orElseThrow(() -> new ResourceNotFound("Chi nhánh của nhân viên không tồn tại"));
            if (store.getStatus() != squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus.ACTIVE) {
                throw new IllegalArgumentException("Không thể kích hoạt nhân viên khi chi nhánh đang INACTIVE");
            }
        }

        employee.setStatus(status);
        return jpaEmployeesRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        var employee = jpaEmployeesRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Nhân viên không tồn tại"));
        employee.softDelete();
        jpaEmployeesRepository.save(employee);
    }
}
