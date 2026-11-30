package squid_team.project.lotte_chicken_backend.controller.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import squid_team.project.lotte_chicken_backend.common.annotation.email.ValidateEmail;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignInRequest {
    @ValidateEmail
    @NotNull
    @NotBlank
    private String email;

    @NotNull
    @NotBlank
    private String password;
}
