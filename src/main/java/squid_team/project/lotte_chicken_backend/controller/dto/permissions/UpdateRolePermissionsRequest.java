package squid_team.project.lotte_chicken_backend.controller.dto.permissions;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateRolePermissionsRequest {
    @NotNull
    private Set<@NotNull @Positive Long> permissionIds;
}

