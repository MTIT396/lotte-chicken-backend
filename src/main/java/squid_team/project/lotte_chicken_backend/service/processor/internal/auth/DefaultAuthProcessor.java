package squid_team.project.lotte_chicken_backend.service.processor.internal.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import squid_team.project.lotte_chicken_backend.exception.ResourceNotFound;
import squid_team.project.lotte_chicken_backend.exception.ValidationFailedException;
import squid_team.project.lotte_chicken_backend.repository.JpaEmployeesRepository;
import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInResponseDto;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInRequestDto;
import squid_team.project.lotte_chicken_backend.service.mapper.employee.EmployeeServiceMapper;
import squid_team.project.lotte_chicken_backend.service.processor.internal.IAuthProcessor;
import squid_team.project.lotte_chicken_backend.util.AesTokenUtil;
import squid_team.project.lotte_chicken_backend.util.JwtUtil;

import java.util.concurrent.TimeUnit;


@Component
@RequiredArgsConstructor
@Slf4j(topic = "SERVICE-AUTH-PROCESSOR")
public class DefaultAuthProcessor implements IAuthProcessor {
    private final JpaEmployeesRepository jpaEmployeesRepository;
    private final EmployeeServiceMapper employeeServiceMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AesTokenUtil aesTokenUtil;
    @Value("${lotte-chicken.expire.hour}")
    private int expireTimeByHour;
    @Value("${lotte-chicken.expire.minute}")
    private int expireTimeByMinute;

    @Override
    public SignInResponseDto signIn(SignInRequestDto request, EmployeeDto employee) {
        Long expiredTime = TimeUnit.HOURS.toMillis(expireTimeByHour);
        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new ResourceNotFound("Wrong password.");
        }
        return SignInResponseDto.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .status(employee.getStatus())
                .accessToken(jwtUtil.generateToken(employee.getEmail(), expiredTime))
                .build();
    }


    @Override
    public void changePassword(String token, String newPassword) throws Exception {
        String[] resultData = aesTokenUtil.decrypt(token);
        var employee = jpaEmployeesRepository.findByFullName(resultData[0])
                .or(() -> jpaEmployeesRepository.findByEmailIgnoreCase(resultData[1]))
                .orElseThrow(() -> new ResourceNotFound("Employee not found."));
        employee.setPassword(passwordEncoder.encode(newPassword));
        jpaEmployeesRepository.save(employee);
    }

    @Override
    public String refreshAccessToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new ValidationFailedException("Invalid refresh token.");
        }
        var email = jwtUtil.extractEmail(token);
        jpaEmployeesRepository.findByFullName(email).orElseThrow(() -> new ResourceNotFound("Employee not found."));
        return jwtUtil.generateToken(email, TimeUnit.HOURS.toMillis(expireTimeByHour));
    }
}
