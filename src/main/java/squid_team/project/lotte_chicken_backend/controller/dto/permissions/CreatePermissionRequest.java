package squid_team.project.lotte_chicken_backend.controller.dto.permissions;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePermissionRequest {
    @NotBlank
    @Size(max = 100)
    private String permissionCode;
    @NotBlank
    @Size(max = 150)
    private String name;
    @NotBlank
    @Size(max = 50)
    private String module;

    @Size(max = 255)
    private String description;
}

