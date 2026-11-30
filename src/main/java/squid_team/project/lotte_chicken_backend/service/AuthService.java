package squid_team.project.lotte_chicken_backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInRequestDto;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInResponseDto;
import squid_team.project.lotte_chicken_backend.service.mapper.employee.EmployeeServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IAuthProcessor;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IEmployeeProcessor;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final JpaEmployeesRepository jpaEmployeesRepository;
    private final IAuthProcessor processor;
    private final IEmployeeProcessor employeeProcessor;
    private final EmployeeServiceMapper employeeServiceMapper;


    public SignInResponseDto signIn(SignInRequestDto request) {
        var user = jpaEmployeesRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new ResourceNotFound("Employee not found."));
        return processor.signIn(request, employeeServiceMapper.toDto(user));
    }


    @Transactional
    public void changePassword(String token, String newPassword) throws Exception {
        processor.changePassword(token, newPassword);
    }

    public String refreshAccessToken(String token) {
        return processor.refreshAccessToken(token);
    }
}