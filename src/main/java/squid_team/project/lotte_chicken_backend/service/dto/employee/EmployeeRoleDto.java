package squid_team.project.lotte_chicken_backend.service.dto.employee;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRoleDto {
    private Long id;
    private String name;
    private String description;
}
