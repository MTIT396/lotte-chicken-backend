package squid_team.project.lotte_chicken_backend.controller.dto.employees;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateEmployeeStatusRequest {
    @NotNull(message = "Trạng thái không được để trống")
    private EmployeeStatus status;
}
