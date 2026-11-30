package squid_team.project.lotte_chicken_backend.controller.dto.roles;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

import squid_team.project.lotte_chicken_backend.controller.dto.permissions.PermissionResponse;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private Long id;
    private String name;
    private String description;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PermissionResponse> permissions;
}

