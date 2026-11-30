package squid_team.project.lotte_chicken_backend.service.dto.auth;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInRequestDto {
    private String email;
    private String password;
}
