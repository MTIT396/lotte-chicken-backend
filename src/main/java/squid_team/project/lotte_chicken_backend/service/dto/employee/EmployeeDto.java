package squid_team.project.lotte_chicken_backend.service.dto.employee;

import lombok.*;
import squid_team.project.lotte_chicken_backend.repository.model.enumeration.EmployeeStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {
    private Long id;
    private Long storeId;
    private String employeeCode;
    private String fullName;
    private String password;
    private String email;
    private String phone;
    private EmployeeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
