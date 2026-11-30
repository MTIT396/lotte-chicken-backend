package squid_team.project.lotte_chicken_backend.controller.dto.roles;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRoleRequest {
    @Pattern(regexp = ".*\\S.*")
    @Size(max = 50)
    private String name;

    @Size(max = 255)
    private String description;
}

