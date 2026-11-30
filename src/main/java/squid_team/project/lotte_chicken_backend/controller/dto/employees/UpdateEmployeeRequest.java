package squid_team.project.lotte_chicken_backend.controller.dto.employees;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateEmployeeRequest {
    @Size(max = 150, message = "Tên nhân viên tối đa 150 ký tự")
    @Pattern(regexp = ".*\\S.*", message = "Tên nhân viên không được để trống")
    private String fullName;

    @Email(message = "Email không hợp lệ")
    @Size(max = 255, message = "Email tối đa 255 ký tự")
    private String email;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String phone;
}
