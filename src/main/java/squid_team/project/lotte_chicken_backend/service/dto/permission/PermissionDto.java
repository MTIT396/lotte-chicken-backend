package squid_team.project.lotte_chicken_backend.service.dto.permission;

import lombok.*;

import java.time.LocalDateTime;

import squid_team.project.lotte_chicken_backend.repository.model.enumeration.GeneralStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionDto {
    private Long id;
    private String permissionCode;
    private String name;
    private String module;
    private String description;
    private GeneralStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}

