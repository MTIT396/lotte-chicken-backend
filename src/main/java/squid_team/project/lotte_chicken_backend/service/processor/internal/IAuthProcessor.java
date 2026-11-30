package squid_team.project.lotte_chicken_backend.service.processor.internal;

import squid_team.project.lotte_chicken_backend.service.dto.employee.EmployeeDto;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInResponseDto;
import squid_team.project.lotte_chicken_backend.service.dto.auth.SignInRequestDto;


public interface IAuthProcessor {

    SignInResponseDto signIn(SignInRequestDto request, EmployeeDto employee);

    void changePassword(String token, String newPassword) throws Exception;

    String refreshAccessToken(String token);
}
