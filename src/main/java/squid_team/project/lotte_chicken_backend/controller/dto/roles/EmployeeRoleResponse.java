package squid_team.project.lotte_chicken_backend.controller.dto.roles;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRoleResponse {
    private Long id;
    private String name;
    private String description;
}
