package squid_team.project.lotte_chicken_backend.service.dto.auth;

import lombok.Builder;
import lombok.Data;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

@Data
@Builder
public class SignInResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private EmployeeStatus status;
    private String accessToken;
}
