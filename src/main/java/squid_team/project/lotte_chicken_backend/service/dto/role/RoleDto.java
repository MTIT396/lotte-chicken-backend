package squid_team.project.lotte_chicken_backend.service.dto.role;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;
import squid_team.project.lotte_chicken_backend.service.dto.permission.PermissionDto;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleDto {
    private Long id;
    private String name;
    private String description;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PermissionDto> permissions;
}

