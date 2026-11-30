package squid_team.project.lotte_chicken_backend.controller.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;


@Data
@Builder
public class SignInResponse {
    private Long id;
    private String fullname;
    private String email;
    private EmployeeStatus status;
    @JsonProperty("access_token")
    private String accessToken;
}
