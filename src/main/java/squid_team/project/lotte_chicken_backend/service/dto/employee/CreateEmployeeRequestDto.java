package squid_team.project.lotte_chicken_backend.service.dto.employee;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmployeeRequestDto {
    private Long storeId;
    private String employeeCode;
    private String fullName;
    private String email;
    private String password;
    private String phone;
}
