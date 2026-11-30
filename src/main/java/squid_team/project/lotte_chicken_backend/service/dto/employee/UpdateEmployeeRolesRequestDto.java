package squid_team.project.lotte_chicken_backend.service.dto.employee;

import lombok.*;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEmployeeRolesRequestDto {
    private Set<Long> roleIds;
}
