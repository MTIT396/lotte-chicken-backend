package squid_team.project.lotte_chicken_backend.controller.dto.store;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateEmployeeRolesRequest {
    @NotNull(message = "Danh sách role không được null")
    private Set<@NotNull @Positive Long> roleIds;
}
