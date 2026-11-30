package squid_team.project.lotte_chicken_backend.controller.dto.employees;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {
    private Long id;
    private Long storeId;
    private String employeeCode;
    private String fullName;
    private String email;
    private String phone;
    private EmployeeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
